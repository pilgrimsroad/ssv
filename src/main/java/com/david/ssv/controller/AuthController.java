package com.david.ssv.controller;

import com.david.ssv.dto.ErrorResponse;
import com.david.ssv.dto.SuccessResponse;
import com.david.ssv.dto.SubscriptionVerificationRequest;
import com.david.ssv.exception.DatabaseUpdateException;
import com.david.ssv.exception.InvalidInputException;
import com.david.ssv.exception.UserAlreadyExistsException;
import com.david.ssv.service.AuthService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import jakarta.validation.Valid;
import java.util.HashMap;
import java.util.Map;

@CrossOrigin(origins = {"https://localhost:8080"}, allowedHeaders = {"POST", "GET", "PATCH", "PUT"})
@Tag(name = "#3_인증요청", description = "독자인증이 되지 않은 회원이 인증확인요청을 하는 API입니다.")
@RestController
@RequiredArgsConstructor
@Validated
public class AuthController {

    private final AuthService authService;
    Logger logger = LoggerFactory.getLogger(this.getClass());

    // 구독인증 3단계
    @Operation(summary = "구독인증 3단계", description = "인증 확인이 필요한 회원정보를 등록합니다.",
            requestBody = @io.swagger.v3.oas.annotations.parameters.RequestBody(
                    content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(implementation = SubscriptionVerificationRequest.class),
                            examples = @ExampleObject(
                                    name = "인증요청 등록 예시",
                                    value = "{\n  \"id\": \"member004\",\n  \"mobile\": \"01022223333\",\n  \"subscriptionActive\": true,\n  \"subscriptionInfo\": {\n    \"mediaCode\": \"NEWS\",\n    \"subscriptionStartDate\": \"2024-12-01\",\n    \"subscriptionEndDate\": \"2025-12-01\",\n    \"readerType\": \"GENERAL\"\n  },\n  \"paymentInfo\": {\n    \"paymentMethod\": \"CARD\",\n    \"firstPaymentMonth\": \"2024-12\"\n  }\n}"
                            )
                    )
            ),
            responses = {
                    @ApiResponse(responseCode = "201", description = "인증요청정보 정상 등록 완료.", content = @Content(mediaType = "application/json")),
                    @ApiResponse(responseCode = "400", description = "잘못된 요청. 입력 데이터가 유효하지 않거나 누락됨", content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponse.class))),
                    @ApiResponse(responseCode = "409", description = "이미 등록된 사용자", content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponse.class))),
                    @ApiResponse(responseCode = "500", description = "서버 오류 발생", content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponse.class)))
            })
    @PostMapping("/regProfile")
    public ResponseEntity<?> insertUserProfile(@Valid @RequestBody SubscriptionVerificationRequest request) {
        Map<String, Object> response = new HashMap<>();
        try {
            // DTO를 서비스로 전달
            authService.insertUserProfile(request);

            response.put("message", "Subscription verification request created successfully");
            return ResponseEntity.status(HttpStatus.CREATED).body(SuccessResponse.of(response));
        } catch (UserAlreadyExistsException e) {
            return ResponseEntity.status(HttpStatus.CONFLICT)
                .body(new ErrorResponse(e.getMessage(), HttpStatus.CONFLICT.value()));
        } catch (InvalidInputException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                .body(new ErrorResponse(e.getMessage(), HttpStatus.BAD_REQUEST.value()));
        } catch (DatabaseUpdateException e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(new ErrorResponse(e.getMessage(), HttpStatus.INTERNAL_SERVER_ERROR.value()));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(new ErrorResponse("서버 오류가 발생했습니다.", HttpStatus.INTERNAL_SERVER_ERROR.value()));
        }
    }
}
