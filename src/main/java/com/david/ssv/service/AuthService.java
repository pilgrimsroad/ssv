package com.david.ssv.service;

import com.david.ssv.dto.SubscriptionVerificationRequest;
import com.david.ssv.entity.PaymentInfo;
import com.david.ssv.entity.SubscriptionInfo;
import com.david.ssv.entity.SubscriptionVerification;
import com.david.ssv.exception.DatabaseUpdateException;
import com.david.ssv.exception.InvalidInputException;
import com.david.ssv.exception.UserAlreadyExistsException;
import com.david.ssv.repository.SubscriptionVerificationJpaRepository;
import com.david.ssv.util.MaskingUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AuthService extends CommonService{
    private final SubscriptionVerificationJpaRepository repository;
    public AuthService(SubscriptionVerificationJpaRepository repository){
        this.repository = repository;
    }
    Logger logger = LoggerFactory.getLogger(this.getClass());

    @Transactional
    public void insertUserProfile(SubscriptionVerificationRequest request) {
        // 모바일 번호 포맷 정리
        String mobile = formatMobileNumber(request.getMobile());

        // 로깅
        logger.info("[INSERT] 구독인증 3단계 : id - {}, mobile - {}, active - {}",
                MaskingUtils.maskId(request.getId()), MaskingUtils.maskMobile(mobile), request.getSubscriptionActive());

        try {
            if (!repository.findByMemberIdAndMobile(request.getId(), mobile).isEmpty()) {
                throw new UserAlreadyExistsException("이미 인증요청이 된 독자입니다. ID: " + request.getId());
            }

            SubscriptionInfo subscriptionInfo = new SubscriptionInfo(
                request.getSubscriptionInfo().getMediaCode(),
                request.getSubscriptionInfo().getSubscriptionStartDate(),
                request.getSubscriptionInfo().getSubscriptionEndDate(),
                request.getSubscriptionInfo().getReaderType()
            );
            PaymentInfo paymentInfo = new PaymentInfo(
                request.getPaymentInfo().getPaymentMethod(),
                request.getPaymentInfo().getFirstPaymentMonth()
            );

            SubscriptionVerification entity = new SubscriptionVerification(
                request.getId(),
                mobile,
                request.getSubscriptionActive(),
                subscriptionInfo,
                paymentInfo
            );
            repository.save(entity);
            logger.info("[INSERT] id - {}, mobile - {}, 결과 : 성공", MaskingUtils.maskId(request.getId()), MaskingUtils.maskMobile(mobile));

        } catch (ArrayIndexOutOfBoundsException e) {
            // 문맥 정보를 추가하여 예외를 다시 던짐
            String errorMessage = String.format("User profile insert failed for ID: %s due to ArrayIndexOutOfBoundsException", request.getId());
            logger.error(errorMessage, e);
            throw new InvalidInputException("크기를 초과한 입력 데이터가 있습니다. ID: " + request.getId(), e);
        } catch (IllegalArgumentException e) {
            // 문맥 정보를 추가하여 예외를 다시 던짐
            String errorMessage = String.format("User profile insert failed for ID: %s due to IllegalArgumentException", request.getId());
            logger.error(errorMessage, e);
            throw new InvalidInputException("입력 값이 유효하지 않습니다. ID: " + request.getId(), e);
        } catch (Exception e) {
            // 기타 예외도 문맥 정보를 추가하여 처리
            String errorMessage = String.format("User profile insert failed for ID: %s due to unexpected exception", request.getId());
            logger.error(errorMessage, e);
            throw new DatabaseUpdateException("내용에 문제가 있거나 오류가 있습니다. ID: " + request.getId(), e);
        }
    }
}
