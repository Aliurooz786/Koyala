package com.koyala.common.util;

import java.util.UUID;

public final class UuidUtils {

    private UuidUtils() {
    }

    public static String newCorrelationId() {
        return UUID.randomUUID().toString();
    }

    public static boolean isValidCorrelationId(String value) {
        if (value == null) {
            return false;
        }
        String trimmed = value.trim();
        if (trimmed.isEmpty() || trimmed.length() > 128) {
            return false;
        }
        return trimmed.chars().allMatch(c ->
                Character.isLetterOrDigit(c) || c == '-' || c == '_');
    }
}
