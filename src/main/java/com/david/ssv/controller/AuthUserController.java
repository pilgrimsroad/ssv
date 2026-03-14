package com.david.ssv.controller;

import com.david.ssv.dto.ApiUserRegisterRequest;
import com.david.ssv.dto.ErrorResponse;
import com.david.ssv.dto.SuccessResponse;
import com.david.ssv.exception.UserAlreadyExistsException;
import com.david.ssv.service.ApiUserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import java.util.Map;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@Tag(name = "#1_사용자등록", description = "구독 인증 시스템을 사용할 사용자 등록 API입니다.")
@RestController
public class AuthUserController {

    private final ApiUserService apiUserService;

    public AuthUserController(ApiUserService apiUserService) {
        this.apiUserService = apiUserService;
    }

    @Operation(summary = "사용자 등록", description = "토큰 발급이 가능한 사용자를 등록합니다.",
            requestBody = @io.swagger.v3.oas.annotations.parameters.RequestBody(
                    content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(implementation = ApiUserRegisterRequest.class),
                            examples = @ExampleObject(
                                    name = "사용자 등록 요청",
                                    value = "{ \"id\": \"user02\", \"password\": \"#!!dkfi\" }"
                            )
                    )
            ),
            responses = {
                    @ApiResponse(responseCode = "201", description = "등록 성공", content = @Content(mediaType = "application/json")),
                    @ApiResponse(responseCode = "400", description = "요청 값 누락", content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponse.class))),
                    @ApiResponse(responseCode = "409", description = "이미 등록된 사용자", content = @Content(mediaType = "application/json", schema = @Schema(implementation = ErrorResponse.class)))
            }
    )
    @PostMapping("/auth/register")
    public ResponseEntity<?> register(@Valid @RequestBody ApiUserRegisterRequest request) {
        try {
            apiUserService.register(request);
            return ResponseEntity.status(HttpStatus.CREATED)
                .body(SuccessResponse.of(Map.of("message", "User registered successfully")));
        } catch (UserAlreadyExistsException e) {
            return ResponseEntity.status(HttpStatus.CONFLICT)
                .body(new ErrorResponse(e.getMessage(), HttpStatus.CONFLICT.value()));
        }
    }

    @Operation(summary = "사용자 목록 조회", description = "등록된 사용자 목록을 조회합니다. 페이지 크기는 20으로 고정됩니다.",
            responses = {
                    @ApiResponse(
                            responseCode = "200",
                            description = "조회 성공",
                            content = @Content(
                                    mediaType = "application/json",
                                    schema = @Schema(implementation = SuccessResponse.class)
                            )
                    )
            }
    )
    @GetMapping("/auth/users")
    public ResponseEntity<SuccessResponse> getUsers(@RequestParam(defaultValue = "0") int page) {
        PageRequest pageRequest = PageRequest.of(page, 20, Sort.by("username").ascending());
        return ResponseEntity.ok(SuccessResponse.of(apiUserService.getUsers(pageRequest)));
    }
}
