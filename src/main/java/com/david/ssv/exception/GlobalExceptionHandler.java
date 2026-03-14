package com.david.ssv.exception;

import com.fasterxml.jackson.databind.exc.UnrecognizedPropertyException;
import com.david.ssv.dto.ErrorResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class GlobalExceptionHandler {

    Logger logger = LoggerFactory.getLogger(this.getClass());

    // 유효성 검증 실패 예외 처리
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ErrorResponse> handleValidationExceptions(MethodArgumentNotValidException ex) {
        String errorMessage = "잘못된 요청입니다.";
        var fieldError = ex.getBindingResult().getFieldError();
        if (fieldError != null) {
            errorMessage = fieldError.getDefaultMessage();
        }
        ErrorResponse errorResponse = new ErrorResponse(errorMessage, HttpStatus.BAD_REQUEST.value());

        // 로그: 자세한 정보 기록
        logger.error("Validation error: " + errorMessage, ex);

        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(errorResponse);
    }

    // 정의되지 않은 필드가 포함된 경우 처리
    @ExceptionHandler(UnrecognizedPropertyException.class)
    public ResponseEntity<ErrorResponse> handleUnrecognizedPropertyException(UnrecognizedPropertyException ex) {
        // 사용자에게 반환할 간단한 메시지
        String userFriendlyMessage = "잘못된 요청: 지원되지 않는 필드가 포함되어 있습니다. [" + ex.getPropertyName() + "]";
        ErrorResponse errorResponse = new ErrorResponse(userFriendlyMessage, HttpStatus.BAD_REQUEST.value());

        // 로그: 개발자를 위한 상세 정보 기록
        String detailedMessage = String.format("Unrecognized field '%s' in %s at line %d, column %d.",
                ex.getPropertyName(), ex.getReferringClass().getSimpleName(),
                ex.getLocation().getLineNr(), ex.getLocation().getColumnNr());
        logger.error("UnrecognizedPropertyException: " + detailedMessage, ex);

        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(errorResponse);
    }

    // 전역 예외 처리
    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErrorResponse> handleGlobalException(Exception ex) {
        String errorMessage = "서버에서 예상치 못한 오류가 발생했습니다.";  // 사용자에게 반환할 메시지
        ErrorResponse errorResponse = new ErrorResponse(errorMessage, HttpStatus.INTERNAL_SERVER_ERROR.value());

        // 로그: 개발자를 위한 자세한 정보 기록
        logger.error("Unexpected error occurred: ", ex);

        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(errorResponse);
    }
}