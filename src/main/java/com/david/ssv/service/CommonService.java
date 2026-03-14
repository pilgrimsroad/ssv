package com.david.ssv.service;

public class CommonService {
    // 모바일 번호 포맷 정리 메서드 (공백 및 하이픈 제거)
    String formatMobileNumber(String mobile) {
        if (mobile == null || mobile.trim().isEmpty()) {
            throw new IllegalArgumentException("모바일 번호가 유효하지 않습니다.");
        }
        return mobile.replaceAll("[-\\s]", "");  // 공백과 '-' 제거
    }
}
