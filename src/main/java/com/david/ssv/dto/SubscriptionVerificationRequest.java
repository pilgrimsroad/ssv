package com.david.ssv.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@NoArgsConstructor
public class SubscriptionVerificationRequest {
    @NotBlank(message = "ID는 필수 입력 값입니다.")
    private String id;

    @NotBlank(message = "휴대폰 번호는 필수 입력 값입니다.")
    private String mobile;

    @NotNull(message = "구독 여부는 필수 입력 값입니다.")
    private Boolean subscriptionActive;

    @Valid
    @NotNull(message = "구독 정보는 필수 입력 값입니다.")
    private SubscriptionInfoRequest subscriptionInfo;

    @Valid
    @NotNull(message = "결제 정보는 필수 입력 값입니다.")
    private PaymentInfoRequest paymentInfo;
}
