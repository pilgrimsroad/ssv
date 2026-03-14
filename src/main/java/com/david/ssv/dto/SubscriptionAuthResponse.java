package com.david.ssv.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public class SubscriptionAuthResponse {
    private String id;
    private String mobile;
    private boolean subscriptionActive;
}
