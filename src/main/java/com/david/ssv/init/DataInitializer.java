package com.david.ssv.init;

import com.david.ssv.entity.ApiUser;
import com.david.ssv.entity.PaymentInfo;
import com.david.ssv.entity.SubscriptionInfo;
import com.david.ssv.entity.SubscriptionVerification;
import com.david.ssv.repository.ApiUserRepository;
import com.david.ssv.repository.SubscriptionVerificationJpaRepository;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.List;
import java.util.Objects;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Component
public class DataInitializer implements CommandLineRunner {

    private final SubscriptionVerificationJpaRepository repository;
    private final ApiUserRepository apiUserRepository;
    private final PasswordEncoder passwordEncoder;

    public DataInitializer(
        SubscriptionVerificationJpaRepository repository,
        ApiUserRepository apiUserRepository,
        PasswordEncoder passwordEncoder
    ) {
        this.repository = repository;
        this.apiUserRepository = apiUserRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public void run(String... args) {
        if (apiUserRepository.findByUsername("user01").isEmpty()) {
            apiUserRepository.save(new ApiUser(
                "user01",
                passwordEncoder.encode("#!!dkfi"),
                "ROLE_USER"
            ));
        }

        if (repository.count() > 0) {
            return;
        }

        List<SubscriptionVerification> samples = new java.util.ArrayList<>();
        for (int i = 1; i <= 30; i++) {
            String memberId = String.format("member%03d", i);
            String mobile = String.format("010%08d", i);
            boolean active = i % 3 != 0;
            String mediaCode = (i % 3 == 0) ? "PRINT" : (i % 2 == 0) ? "DIGITAL" : "NEWS";
            String readerType = (i % 2 == 0) ? "STUDENT" : "GENERAL";
            String paymentMethod = (i % 2 == 0) ? "BANK_TRANSFER" : "CARD";

            samples.add(new SubscriptionVerification(
                memberId,
                mobile,
                active,
                new SubscriptionInfo(
                    mediaCode,
                    LocalDate.now().minusMonths(i),
                    active ? LocalDate.now().plusMonths(12) : LocalDate.now().minusDays(1),
                    readerType
                ),
                new PaymentInfo(paymentMethod, YearMonth.now().minusMonths(i))
            ));
        }

        repository.saveAll(Objects.requireNonNull(samples, "samples must not be null"));
    }
}
