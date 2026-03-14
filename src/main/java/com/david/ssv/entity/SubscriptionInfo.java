package com.david.ssv.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import java.time.LocalDate;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Embeddable
@Getter
@NoArgsConstructor
@AllArgsConstructor
public class SubscriptionInfo {

    @Column(name = "subscription_media_code", nullable = false)
    private String mediaCode;

    @Column(name = "subscription_start_date", nullable = false)
    private LocalDate startDate;

    @Column(name = "subscription_end_date", nullable = false)
    private LocalDate endDate;

    @Column(name = "reader_type", nullable = false)
    private String readerType;
}
