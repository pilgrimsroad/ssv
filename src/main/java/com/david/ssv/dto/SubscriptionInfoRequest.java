package com.david.ssv.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.time.LocalDate;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@NoArgsConstructor
public class SubscriptionInfoRequest {
    @NotBlank(message = "구독 매체 코드는 필수 입력 값입니다.")
    private String mediaCode;

    @NotNull(message = "구독 시작일자는 필수 입력 값입니다.")
    private LocalDate subscriptionStartDate;

    @NotNull(message = "구독 종료일자는 필수 입력 값입니다.")
    private LocalDate subscriptionEndDate;

    @NotBlank(message = "독자 타입은 필수 입력 값입니다.")
    private String readerType;
}
