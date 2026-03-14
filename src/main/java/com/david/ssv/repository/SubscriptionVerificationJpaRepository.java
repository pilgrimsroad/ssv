package com.david.ssv.repository;

import com.david.ssv.entity.SubscriptionVerification;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface SubscriptionVerificationJpaRepository extends JpaRepository<SubscriptionVerification, Long> {
    List<SubscriptionVerification> findByMemberId(String memberId);

    List<SubscriptionVerification> findByMemberIdAndMobile(String memberId, String mobile);
}
