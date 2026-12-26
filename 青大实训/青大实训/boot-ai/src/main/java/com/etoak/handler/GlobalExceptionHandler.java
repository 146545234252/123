package com.etoak.handler;

import com.etoak.exception.CustomException;
import com.etoak.system.vo.ResultVO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.validation.ObjectError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.List;
import java.util.stream.Collectors;

@RestControllerAdvice
@Slf4j
public class GlobalExceptionHandler {

    /**
     * 处理自定义异常
     */
    @ExceptionHandler
    public ResultVO<Object> handle(CustomException e) {
        log.error(e.getMessage(), e);
        return ResultVO.failed(e.getMessage());
    }

    /**
     * 处理其它异常  返回系统异常
     */
    @ExceptionHandler
    public ResultVO<Object> handle(Exception e) {
        log.error(e.getMessage(), e);
        return ResultVO.failed();
    }

    /**
     * 处理校验异常 MethodArgumentNotValidException
     */
    @ExceptionHandler
    public ResultVO<Object> handle(MethodArgumentNotValidException e) {
        log.error(e.getMessage(), e);

        // [{defaultMessage = "name不能为空"}, {defaultMessage = "age不能为空"}]
        // "name不能为空; age不能为空"
        String message = e.getAllErrors().stream().map(ObjectError::getDefaultMessage)
                .collect(Collectors.joining("; "));
        return ResultVO.failed(message);
    }

}
