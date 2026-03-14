package com.david.ssv.util;

public final class MaskingUtils {
    private MaskingUtils() {}

    public static String maskId(String id) {
        if (id == null || id.isBlank()) {
            return "";
        }
        return maskGeneric(id.trim(), 2, 2);
    }

    public static String maskMobile(String mobile) {
        if (mobile == null || mobile.isBlank()) {
            return "";
        }
        String normalized = mobile.replaceAll("[-\\s]", "");
        int length = normalized.length();
        if (length <= 4) {
            return "****";
        }
        return "*".repeat(Math.max(0, length - 4)) + normalized.substring(length - 4);
    }

    private static String maskGeneric(String value, int keepStart, int keepEnd) {
        int length = value.length();
        if (length <= keepStart + keepEnd) {
            return "*".repeat(Math.max(1, length));
        }
        String start = value.substring(0, keepStart);
        String end = value.substring(length - keepEnd);
        return start + "*".repeat(length - keepStart - keepEnd) + end;
    }
}
