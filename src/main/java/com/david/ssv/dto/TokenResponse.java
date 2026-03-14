package com.david.ssv.dto;

import java.time.Instant;
import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public class TokenResponse {
    private String tokenType;
    private String accessToken;
    private Instant expiresAt;
}
