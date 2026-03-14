package com.david.ssv.controller;

import com.david.ssv.dto.DuplicateSubscriptionResponse;
import com.david.ssv.dto.ErrorResponse;
import com.david.ssv.dto.SubscriptionLookupRequest;
import com.david.ssv.dto.SuccessResponse;
import com.david.ssv.service.SubscriptionLookupService;
import com.david.ssv.util.MaskingUtils;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

@Tag(name = "#2_구독인증", description = "구독자 여부 판정을 위한 상세 조회 API입니다.")
@RestController
public class SubscriptionLookupController {

    private final SubscriptionLookupService subscriptionLookupService;
    private final Logger logger = LoggerFactory.getLogger(this.getClass());

    public SubscriptionLookupController(SubscriptionLookupService subscriptionLookupService) {
        this.subscriptionLookupService = subscriptionLookupService;
    }

    @Operation(summary = "구독 조회", description = "구독자 판정을 위한 상세 정보를 반환합니다. ID로 1차 조회 후, 중복 시 ID+휴대폰으로 재조회합니다.",
            requestBody = @io.swagger.v3.oas.annotations.parameters.RequestBody(
                    content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(implementation = SubscriptionLookupRequest.class),
                            examples = @ExampleObject(
                                    name = "구독 조회 요청",
                                    value = "{ \"id\": \"member001\", \"mobile\": \"01012345678\" }"
                            )
                    )
            ),
            responses = {
                    @ApiResponse(
                            responseCode = "200",
                            description = "조회 성공",
                            content = @Content(
                                    mediaType = "application/json",
                                    schema = @Schema(implementation = SuccessResponse.class),
                                    examples = @ExampleObject(
                                            name = "구독 정보",
                                            value = "{\n  \"success\": true,\n  \"data\": {\n    \"id\": \"member001\",\n    \"mobile\": \"01012345678\",\n    \"subscriptionActive\": true,\n    \"subscriptionInfo\": {\n      \"mediaCode\": \"NEWS\",\n      \"subscriptionStartDate\": \"2024-12-01\",\n      \"subscriptionEndDate\": \"2025-12-01\",\n      \"readerType\": \"GENERAL\"\n    },\n    \"paymentInfo\": {\n      \"paymentMethod\": \"CARD\",\n      \"firstPaymentMonth\": \"2024-12\"\n    }\n  }\n}"
                                    )
                            )
                    ),
                    @ApiResponse(
                            responseCode = "404",
                            description = "구독 정보 없음",
                            content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponse.class))
                    ),
                    @ApiResponse(
                            responseCode = "409",
                            description = "구독 정보 중복",
                            content = @Content(
                                    mediaType = "application/json",
                                    schema = @Schema(implementation = DuplicateSubscriptionResponse.class),
                                    examples = @ExampleObject(
                                            name = "중복 응답",
                                            value = "{\n  \"message\": \"구독정보가 여러개입니다.\",\n  \"items\": [\n    {\n      \"id\": \"member001\",\n      \"mobile\": \"01012345678\",\n      \"subscriptionActive\": true,\n      \"subscriptionInfo\": {\n        \"mediaCode\": \"NEWS\",\n        \"subscriptionStartDate\": \"2024-12-01\",\n        \"subscriptionEndDate\": \"2025-12-01\",\n        \"readerType\": \"GENERAL\"\n      },\n      \"paymentInfo\": {\n        \"paymentMethod\": \"CARD\",\n        \"firstPaymentMonth\": \"2024-12\"\n      }\n    }\n  ]\n}"
                                    )
                            )
                    ),
                    @ApiResponse(
                            responseCode = "500",
                            description = "서버 오류",
                            content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponse.class))
                    )
            }
    )
    @PostMapping("/subscription/lookup")
    public ResponseEntity<?> lookup(@Valid @RequestBody SubscriptionLookupRequest request) {
        String id = request.getId();
        String mobile = request.getMobile();
        try {
            SubscriptionLookupService.LookupResult result = subscriptionLookupService.lookup(id, mobile);
            switch (result.getType()) {
                case NOT_FOUND -> {
                    return ResponseEntity.status(HttpStatus.NOT_FOUND)
                        .body(new ErrorResponse("구독 정보가 없습니다.", HttpStatus.NOT_FOUND.value()));
                }
                case SINGLE -> {
                    logger.info("[INTO] 구독조회 : ID - {}, MOBILE - {}",
                        MaskingUtils.maskId(id),
                        MaskingUtils.maskMobile(mobile));
                    return ResponseEntity.ok(SuccessResponse.of(result.getSingle()));
                }
                case MULTIPLE -> {
                    return ResponseEntity.status(HttpStatus.CONFLICT)
                        .body(new DuplicateSubscriptionResponse("구독정보가 여러개입니다.", result.getMultiple()));
                }
                default -> {
                    return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                        .body(new ErrorResponse("서버 오류가 발생했습니다.", HttpStatus.INTERNAL_SERVER_ERROR.value()));
                }
            }
        } catch (Exception e) {
            logger.error("구독조회 처리 중 오류 발생: {}", e.getMessage(), e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(new ErrorResponse("서버 오류가 발생했습니다.", HttpStatus.INTERNAL_SERVER_ERROR.value()));
        }
    }
}
