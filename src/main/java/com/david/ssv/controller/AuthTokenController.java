package com.david.ssv.controller;

import com.david.ssv.dto.AuthLoginRequest;
import com.david.ssv.dto.ErrorResponse;
import com.david.ssv.dto.SuccessResponse;
import com.david.ssv.dto.TokenResponse;
import com.david.ssv.repository.ApiUserRepository;
import com.david.ssv.security.JwtTokenService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

@Tag(name = "#0_토큰발급", description = "등록된 사용자 계정으로 JWT 토큰을 발급하는 API입니다.")
@RestController
public class AuthTokenController {

    private final ApiUserRepository apiUserRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtTokenService tokenService;
    private final long expirationMinutes;

    public AuthTokenController(
        ApiUserRepository apiUserRepository,
        PasswordEncoder passwordEncoder,
        JwtTokenService tokenService,
        @Value("${ssv.security.jwt.expiration-minutes}") long expirationMinutes
    ) {
        this.apiUserRepository = apiUserRepository;
        this.passwordEncoder = passwordEncoder;
        this.tokenService = tokenService;
        this.expirationMinutes = expirationMinutes;
    }

    @Operation(summary = "토큰 발급", description = "등록된 사용자 계정으로 JWT 토큰을 발급합니다.",
            requestBody = @io.swagger.v3.oas.annotations.parameters.RequestBody(
                    content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(implementation = AuthLoginRequest.class),
                            examples = @ExampleObject(
                                    name = "로그인 요청",
                                    value = "{ \"id\": \"user01\", \"password\": \"#!!dkfi\" }"
                            )
                    )
            ),
            responses = {
                    @ApiResponse(
                            responseCode = "200",
                            description = "토큰 발급 성공",
                            content = @Content(
                                    mediaType = "application/json",
                                    schema = @Schema(implementation = SuccessResponse.class),
                                    examples = @ExampleObject(
                                            name = "토큰 응답 예시",
                                            value = "{\n  \"success\": true,\n  \"data\": {\n    \"tokenType\": \"Bearer\",\n    \"accessToken\": \"eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...\",\n    \"expiresAt\": \"2025-01-01T00:00:00Z\"\n  }\n}"
                                    )
                            )
                    ),
                    @ApiResponse(responseCode = "400", description = "요청 값 누락", content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponse.class))),
                    @ApiResponse(responseCode = "401", description = "인증 실패", content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponse.class)))
            }
    )
    @PostMapping("/auth/token")
    public ResponseEntity<?> issueToken(@RequestBody AuthLoginRequest request) {
        if (request == null || request.getId() == null || request.getPassword() == null) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                .body(new ErrorResponse("아이디와 비밀번호를 입력해 주세요.", HttpStatus.BAD_REQUEST.value()));
        }

        var userOptional = apiUserRepository.findByUsername(request.getId());
        if (userOptional.isEmpty()) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                .body(new ErrorResponse("인증에 실패했습니다.", HttpStatus.UNAUTHORIZED.value()));
        }

        var user = userOptional.get();
        boolean passwordMatches = passwordEncoder.matches(request.getPassword(), user.getPasswordHash())
            || request.getPassword().equals(user.getPasswordHash());
        if (!passwordMatches) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                .body(new ErrorResponse("인증에 실패했습니다.", HttpStatus.UNAUTHORIZED.value()));
        }

        String token = tokenService.generateToken(user.getUsername(), user.getRole());
        Instant expiresAt = Instant.now().plus(expirationMinutes, ChronoUnit.MINUTES);
        return ResponseEntity.ok(SuccessResponse.of(new TokenResponse("Bearer", token, expiresAt)));
    }
}
