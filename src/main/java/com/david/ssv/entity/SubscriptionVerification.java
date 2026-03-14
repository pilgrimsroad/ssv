package com.david.ssv.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Embedded;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "subscription_verification")
@Getter
@NoArgsConstructor
public class SubscriptionVerification {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "member_id", nullable = false)
    private String memberId;

    @Column(name = "mobile", nullable = false)
    private String mobile;

    @Column(name = "subscription_active", nullable = false)
    private boolean subscriptionActive;

    @Embedded
    private SubscriptionInfo subscriptionInfo;

    @Embedded
    private PaymentInfo paymentInfo;

    public SubscriptionVerification(
        String memberId,
        String mobile,
        boolean subscriptionActive,
        SubscriptionInfo subscriptionInfo,
        PaymentInfo paymentInfo
    ) {
        this.memberId = memberId;
        this.mobile = mobile;
        this.subscriptionActive = subscriptionActive;
        this.subscriptionInfo = subscriptionInfo;
        this.paymentInfo = paymentInfo;
    }
}
