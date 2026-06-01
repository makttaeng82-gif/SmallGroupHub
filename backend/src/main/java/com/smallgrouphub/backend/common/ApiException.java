package com.smallgrouphub.backend.common;

import org.springframework.http.HttpStatus;

public class ApiException extends RuntimeException {
    private final HttpStatus status;

    // 서비스 계층에서 HTTP 상태 코드와 메시지를 함께 던지기 위한 예외입니다.
    // 예: 권한 없음은 403, 찾을 수 없음은 404로 응답하게 만들 수 있습니다.
    public ApiException(HttpStatus status, String message) {
        super(message);
        this.status = status;
    }

    public HttpStatus getStatus() {
        return status;
    }
}
