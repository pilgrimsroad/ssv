package com.david.ssv.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public class SubscriptionVerificationResponse {
    private String id;
    private String mobile;
    private boolean subscriptionActive;
    private SubscriptionInfoResponse subscriptionInfo;
    private PaymentInfoResponse paymentInfo;
}
