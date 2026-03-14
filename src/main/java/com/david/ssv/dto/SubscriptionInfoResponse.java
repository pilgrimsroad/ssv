package com.david.ssv.dto;

import java.time.LocalDate;
import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public class SubscriptionInfoResponse {
    private String mediaCode;
    private LocalDate subscriptionStartDate;
    private LocalDate subscriptionEndDate;
    private String readerType;
}
