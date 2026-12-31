package com.tablelink.backoffice.common.presentation.exception;

import com.tablelink.backoffice.common.exception.BusinessException;
import com.tablelink.backoffice.common.exception.ErrorCode;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class ApiExceptionHandler {

    @ExceptionHandler(BusinessException.class)
    public ResponseEntity<ProblemDetail> handleBusiness(
            BusinessException ex,
            HttpServletRequest request
    ) {
        ErrorCode code = ex.getErrorCode();

        HttpStatus status = toHttpStatus(code);

        ProblemDetail body =
                ProblemDetail.forStatusAndDetail(
                        status,
                        ex.getMessage()
                );

        body.setTitle(code.name());
        body.setProperty("code", code.name());
        body.setProperty("path", request.getRequestURI());

        return ResponseEntity.status(status).body(body);
    }

    private HttpStatus toHttpStatus(ErrorCode code) {
        return switch (code) {
            case APPLICATION_NOT_FOUND ->
                    HttpStatus.NOT_FOUND;

            case INVALID_APPLICATION_STATUS, INVALID_INPUT ->
                    HttpStatus.BAD_REQUEST;

            case ACCESS_DENIED ->
                    HttpStatus.FORBIDDEN;

            case EXTERNAL_SERVICE_FAILURE ->
                    HttpStatus.INTERNAL_SERVER_ERROR;

            case AI_REVIEW_FAILED ->
                    HttpStatus.SERVICE_UNAVAILABLE;
        };
    }
}