package com.david.ssv.entity;

import com.david.ssv.entity.converter.YearMonthAttributeConverter;
import jakarta.persistence.Column;
import jakarta.persistence.Convert;
import jakarta.persistence.Embeddable;
import java.time.YearMonth;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Embeddable
@Getter
@NoArgsConstructor
@AllArgsConstructor
public class PaymentInfo {

    @Column(name = "payment_method", nullable = false)
    private String paymentMethod;

    @Convert(converter = YearMonthAttributeConverter.class)
    @Column(name = "first_payment_month", nullable = false, length = 7)
    private YearMonth firstPaymentMonth;
}
