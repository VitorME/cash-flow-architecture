package com.vitorme.consolidation.infrastructure.web.util;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

public interface IHttpLogUtils {

    public static final String HEADER_REQUEST_ID = "X-Request-Id";

    public static final int MAX_BODY_SIZE = 256;
    public static final long SLOW_THRESHOLD = 1000;

    public default Logger log() {
        return LoggerFactory.getLogger(this.getClass());
    }

    public default String getRequestId(HttpServletRequest request) {
        return (String) request.getAttribute(HEADER_REQUEST_ID);
    }

    public default void logReceived(HttpServletRequest request) {
        String reqInfo = requestInfo(request);
        log().info(
            "new: {}", reqInfo
        );
    }

    public default void logDenied(HttpServletRequest request, String reason) {
        String reqInfo = requestInfo(request);
        log().info(
            "DENIED: {} - {}", reqInfo, reason
        );
    }

    public default void logRequestBody(HttpServletRequest request, Object body) {
        String bodyInfo = body != null ? body.toString() : "NULL";
        log().debug(
            "Payload {}", bodyInfo
        );
    }

    public default void logResponseBody(HttpServletRequest request, HttpStatus status, Object body) {
        String statusInfo = String.format("%s(%s)", status.name(), status.value());
        String bodyInfo = bodyInfo(body);
        log().debug(
            "Response {} - {}", statusInfo, bodyInfo
        );
    }

    public default void logReturn(HttpServletRequest request, HttpServletResponse response, Long duration) {
        String reqInfo = requestInfo(request);
        String respInfo = responseInfo(response);
        String timeInfo = durationInfo(duration);
        int code = response.getStatus();
        String statusName = HttpStatus.valueOf(code).name();
        log().info(
            "{}: {} - {}, {}, {}", code, reqInfo, statusName, timeInfo, respInfo
        );
        logIf5xxStatus(request, HttpStatus.valueOf(code));
        if (duration >= SLOW_THRESHOLD) {
            log().warn("Slow Request - {}", timeInfo);
        }
    }

    public default void logErrorResponse(HttpServletRequest request, HttpStatus status, Object body) {
        String statusInfo = String.format("%s(%s)", status.name(), status.value());
        String bodyInfo = body.toString();
        log().debug(
            "Error Response {} - {}", statusInfo, bodyInfo
        );
    }

    public default void logExpectedError(HttpServletRequest request, Throwable exception) {
        String exceptionName = exception.getClass().getName();
        String excpetionDetails = exception.getMessage();
        log().warn(
            "Expected Exception {} - {}", exceptionName, excpetionDetails
        );
    }

    public default void logUnexpectedError(HttpServletRequest request, Throwable exception) {
        String exceptionName = exception.getClass().getName();
        String excpetionDetails = exception.getMessage();
        exception.printStackTrace();
        log().error(
            "Unexpected Exception {} - {}", exceptionName, excpetionDetails
        );
    }

    public default void logIf5xxStatus(HttpServletRequest request, HttpStatus status) {
        if (!status.is5xxServerError()) {
            return;
        }
        String statusInfo = String.format("%s(%s)", status.name(), status.value());
        log().warn(
            "Status 5xx - {}", statusInfo
        );
    }

    // AUX //

    private String requestInfo(HttpServletRequest request) {
        if (request == null) { return "NULL REQUEST"; }
        String query = (request.getQueryString() != null)? "?" + request.getQueryString() : "";
        return String.format("%s %s %s%s",
            request.getScheme().toUpperCase(),
            request.getMethod(),
            request.getServletPath(),
            query
        );
    }

    private String responseInfo(HttpServletResponse response) {
        if (response == null) { return "NULL RESPONSE"; }
        String length = response.getHeader("Content-Length");
        length = (length != null) ? length : "0";
        String type = response.getContentType();
        type = (type != null) ? type.replace(";charset=", " ") : "NONE";
        return String.format("%s bytes, %s", length, type);
    }

    private String bodyInfo(Object body) {
        if (body == null) { return "NO BODY"; }
        return this.shrink(body.toString(), MAX_BODY_SIZE);
    }

    private String durationInfo(Long duration) {
        if (duration == null) { return "? ms"; }
        return String.format("%d ms", duration);
    }

    private String shrink(String str, int maxSize) {
        if (str == null || str.length() <= maxSize) { return str; }
        return str.substring(0, maxSize-1) + "...";
    }

}
