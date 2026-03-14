package com.david.ssv.dto;

import java.util.List;
import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public class DuplicateSubscriptionResponse {
    private String message;
    private List<SubscriptionVerificationResponse> items;
}
