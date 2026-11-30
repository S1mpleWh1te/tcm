package com.erp.tcm.config;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.time.format.DateTimeParseException;
import java.util.Map;

/**
 * 统一处理参数格式错误，避免把异常堆栈当成 500 返回给前端。
 * 注意：不能捕获 IllegalStateException（“身份信息过期”依赖 500 状态让前端退出登录）。
 */
@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(DateTimeParseException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public Map<String, String> handleDateTimeParse(DateTimeParseException e) {
        return Map.of("msg", "日期格式不正确，应为 yyyy-MM-dd");
    }
}
