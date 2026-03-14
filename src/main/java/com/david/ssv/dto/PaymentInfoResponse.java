package com.david.ssv.dto;

import java.time.YearMonth;
import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public class PaymentInfoResponse {
    private String paymentMethod;
    private YearMonth firstPaymentMonth;
}
