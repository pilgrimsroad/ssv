package com.david.ssv.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.time.YearMonth;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@NoArgsConstructor
public class PaymentInfoRequest {
    @NotBlank(message = "결제 수단은 필수 입력 값입니다.")
    private String paymentMethod;

    @NotNull(message = "최초 결제월은 필수 입력 값입니다.")
    @JsonFormat(pattern = "yyyy-MM")
    private YearMonth firstPaymentMonth;
}
