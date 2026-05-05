package cn.localbundle.trade.trigger.http;

import cn.localbundle.trade.api.response.Response;
import cn.localbundle.trade.types.enums.ResponseCode;
import cn.localbundle.trade.types.exception.AppException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.validation.BindException;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import javax.validation.ConstraintViolationException;

@Slf4j
@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public Response<Object> handleMethodArgumentNotValidException(MethodArgumentNotValidException e) {
        return illegalParameterResponse(e.getBindingResult().getFieldError());
    }

    @ExceptionHandler(BindException.class)
    public Response<Object> handleBindException(BindException e) {
        return illegalParameterResponse(e.getBindingResult().getFieldError());
    }

    @ExceptionHandler(ConstraintViolationException.class)
    public Response<Object> handleConstraintViolationException(ConstraintViolationException e) {
        return Response.builder()
                .code(ResponseCode.ILLEGAL_PARAMETER.getCode())
                .info(defaultMessage(e.getMessage(), ResponseCode.ILLEGAL_PARAMETER.getInfo()))
                .build();
    }

    @ExceptionHandler(AppException.class)
    public Response<Object> handleAppException(AppException e) {
        return Response.builder()
                .code(defaultMessage(e.getCode(), ResponseCode.UN_ERROR.getCode()))
                .info(defaultMessage(e.getInfo(), ResponseCode.UN_ERROR.getInfo()))
                .build();
    }

    @ExceptionHandler(DataIntegrityViolationException.class)
    public Response<Object> handleDataIntegrityViolationException(DataIntegrityViolationException e) {
        log.error("data integrity violation", e);
        String message = "request data violates persistence constraints";
        Throwable rootCause = e.getRootCause();
        if (rootCause != null && rootCause.getMessage() != null && rootCause.getMessage().contains("out_trade_no")) {
            message = "outTradeNo length must be <= 12";
        }
        return Response.builder()
                .code(ResponseCode.ILLEGAL_PARAMETER.getCode())
                .info(message)
                .build();
    }

    @ExceptionHandler(Exception.class)
    public Response<Object> handleException(Exception e) {
        log.error("unexpected service exception", e);
        return Response.builder()
                .code(ResponseCode.UN_ERROR.getCode())
                .info(ResponseCode.UN_ERROR.getInfo())
                .build();
    }

    private Response<Object> illegalParameterResponse(FieldError fieldError) {
        String message = fieldError != null ? fieldError.getDefaultMessage() : ResponseCode.ILLEGAL_PARAMETER.getInfo();
        return Response.builder()
                .code(ResponseCode.ILLEGAL_PARAMETER.getCode())
                .info(message)
                .build();
    }

    private String defaultMessage(String source, String fallback) {
        if (source == null || source.trim().isEmpty()) {
            return fallback;
        }
        return source;
    }

}

