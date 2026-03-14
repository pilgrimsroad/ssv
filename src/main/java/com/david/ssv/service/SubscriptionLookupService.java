package com.david.ssv.service;

import com.david.ssv.dto.PaymentInfoResponse;
import com.david.ssv.dto.SubscriptionAuthResponse;
import com.david.ssv.dto.SubscriptionInfoResponse;
import com.david.ssv.dto.SubscriptionVerificationResponse;
import com.david.ssv.entity.SubscriptionVerification;
import com.david.ssv.repository.SubscriptionVerificationJpaRepository;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.util.List;
import java.util.concurrent.TimeUnit;
import org.springframework.stereotype.Service;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.RedisTemplate;

@Service
public class SubscriptionLookupService extends CommonService {

    private final SubscriptionVerificationJpaRepository repository;
    private final RedisTemplate<String, String> redisTemplate;
    private final ObjectMapper objectMapper;
    private final long cacheTtlSeconds;

    public SubscriptionLookupService(
        SubscriptionVerificationJpaRepository repository,
        RedisTemplate<String, String> redisTemplate,
        ObjectMapper objectMapper,
        @Value("${ssv.redis.cache-ttl-seconds}") long cacheTtlSeconds
    ) {
        this.repository = repository;
        this.redisTemplate = redisTemplate;
        this.objectMapper = objectMapper;
        this.cacheTtlSeconds = cacheTtlSeconds;
    }

    public LookupResult lookup(String id, String mobile) {
        String cacheKey = buildCacheKey(id, mobile);
        LookupResult cached = getCached(cacheKey);
        if (cached != null) {
            return cached;
        }

        List<SubscriptionVerification> idMatches = repository.findByMemberId(id);
        if (idMatches.isEmpty()) {
            cache(cacheKey, LookupResult.notFound());
            return LookupResult.notFound();
        }
        if (idMatches.size() == 1) {
            LookupResult result = LookupResult.single(toResponse(idMatches.get(0)));
            cache(cacheKey, result);
            return result;
        }
        if (mobile == null || mobile.isBlank()) {
            LookupResult result = LookupResult.multiple(toResponses(idMatches));
            cache(cacheKey, result);
            return result;
        }

        String normalizedMobile = formatMobileNumber(mobile);
        List<SubscriptionVerification> combined = repository.findByMemberIdAndMobile(id, normalizedMobile);
        if (combined.isEmpty()) {
            cache(cacheKey, LookupResult.notFound());
            return LookupResult.notFound();
        }
        if (combined.size() == 1) {
            LookupResult result = LookupResult.single(toResponse(combined.get(0)));
            cache(cacheKey, result);
            return result;
        }
        LookupResult result = LookupResult.multiple(toResponses(combined));
        cache(cacheKey, result);
        return result;
    }

    private SubscriptionVerificationResponse toResponse(SubscriptionVerification verification) {
        SubscriptionInfoResponse subscriptionInfo = new SubscriptionInfoResponse(
            verification.getSubscriptionInfo().getMediaCode(),
            verification.getSubscriptionInfo().getStartDate(),
            verification.getSubscriptionInfo().getEndDate(),
            verification.getSubscriptionInfo().getReaderType()
        );
        PaymentInfoResponse paymentInfo = new PaymentInfoResponse(
            verification.getPaymentInfo().getPaymentMethod(),
            verification.getPaymentInfo().getFirstPaymentMonth()
        );
        return new SubscriptionVerificationResponse(
            verification.getMemberId(),
            verification.getMobile(),
            verification.isSubscriptionActive(),
            subscriptionInfo,
            paymentInfo
        );
    }

    private List<SubscriptionVerificationResponse> toResponses(List<SubscriptionVerification> items) {
        return items.stream().map(this::toResponse).toList();
    }

    public SubscriptionAuthResponse toAuthResponse(SubscriptionVerificationResponse response) {
        return new SubscriptionAuthResponse(
            response.getId(),
            response.getMobile(),
            response.isSubscriptionActive()
        );
    }

    private String buildCacheKey(String id, String mobile) {
        String mobilePart = (mobile == null || mobile.isBlank()) ? "none" : formatMobileNumber(mobile);
        return "lookup:" + id + ":" + mobilePart;
    }

    private LookupResult getCached(String cacheKey) {
        try {
            String cached = redisTemplate.opsForValue().get(cacheKey);
            if (cached == null || cached.isBlank()) {
                return null;
            }
            return objectMapper.readValue(cached, LookupResult.class);
        } catch (Exception e) {
            return null;
        }
    }

    private void cache(String cacheKey, LookupResult result) {
        try {
            String payload = objectMapper.writeValueAsString(result);
            redisTemplate.opsForValue().set(cacheKey, payload, cacheTtlSeconds, TimeUnit.SECONDS);
        } catch (JsonProcessingException e) {
            // ignore cache serialization failures
        } catch (RuntimeException e) {
            // Redis 연결 실패 시 캐시 저장을 건너뜀
        }
    }

    public static class LookupResult {
        public enum Type { NOT_FOUND, SINGLE, MULTIPLE }

        private final Type type;
        private final SubscriptionVerificationResponse single;
        private final List<SubscriptionVerificationResponse> multiple;

        private LookupResult() {
            this.type = null;
            this.single = null;
            this.multiple = null;
        }

        private LookupResult(Type type, SubscriptionVerificationResponse single, List<SubscriptionVerificationResponse> multiple) {
            this.type = type;
            this.single = single;
            this.multiple = multiple;
        }

        public static LookupResult notFound() {
            return new LookupResult(Type.NOT_FOUND, null, null);
        }

        public static LookupResult single(SubscriptionVerificationResponse single) {
            return new LookupResult(Type.SINGLE, single, null);
        }

        public static LookupResult multiple(List<SubscriptionVerificationResponse> multiple) {
            return new LookupResult(Type.MULTIPLE, null, multiple);
        }

        public Type getType() {
            return type;
        }

        public SubscriptionVerificationResponse getSingle() {
            return single;
        }

        public List<SubscriptionVerificationResponse> getMultiple() {
            return multiple;
        }
    }
}
