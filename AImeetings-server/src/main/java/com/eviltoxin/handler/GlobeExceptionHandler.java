package com.eviltoxin.handler;

import com.eviltoxin.exception.BaseException;
import com.eviltoxin.result.Result;
import io.swagger.v3.oas.annotations.Hidden;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.context.request.async.AsyncRequestNotUsableException;

@Hidden
@Slf4j
@RestControllerAdvice
public class GlobeExceptionHandler {
    @ExceptionHandler(BaseException.class)
    public Result<?> exceptionHandler(BaseException e) {
        return Result.error(e.getMessage());
    }

    @ExceptionHandler(Exception.class)
    public void exceptionHandler(Exception e) {
        log.error("系统异常：", e);
    }

    /**
     * 处理 SSE 连接断开导致的异常（忽略此类日志）
     */
    @ExceptionHandler(AsyncRequestNotUsableException.class)
    public void handleAsyncDisconnect(AsyncRequestNotUsableException e) {
        // 什么都不做，或者只打一行简单的 debug 日志
        log.debug("SSE 客户端连接已断开");
    }
}
