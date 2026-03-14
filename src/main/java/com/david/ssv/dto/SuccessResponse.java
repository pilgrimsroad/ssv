package com.david.ssv.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public class SuccessResponse {
    private boolean success;
    private Object data;

    public static SuccessResponse of(Object data) {
        return new SuccessResponse(true, data);
    }
}
