package com.r304.carrental.common.web;

import com.r304.carrental.common.exception.BusinessException;
import com.r304.carrental.common.exception.NotFoundException;
import com.r304.carrental.common.exception.RateLimitExceededException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import org.apache.catalina.connector.ClientAbortException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.DataAccessException;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.MissingRequestHeaderException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.servlet.resource.NoResourceFoundException;

@RestControllerAdvice
public class GlobalExceptionHandler {

    private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    @ExceptionHandler(NotFoundException.class)
    @ResponseStatus(HttpStatus.NOT_FOUND)
    public ApiResponse<Void> handleNotFound(NotFoundException exception) {
        return ApiResponse.fail(exception.getMessage());
    }

    @ExceptionHandler(BusinessException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public ApiResponse<Void> handleBusiness(BusinessException exception) {
        return ApiResponse.fail(exception.getMessage());
    }

    @ExceptionHandler(RateLimitExceededException.class)
    @ResponseStatus(HttpStatus.TOO_MANY_REQUESTS)
    public ApiResponse<Void> handleRateLimit(RateLimitExceededException exception) {
        return ApiResponse.fail(exception.getMessage());
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public ApiResponse<Void> handleValidation(MethodArgumentNotValidException exception) {
        String message = exception.getBindingResult().getFieldErrors().stream()
                .findFirst()
                .map(error -> error.getField() + ": " + error.getDefaultMessage())
                .orElse("请求参数校验失败");
        return ApiResponse.fail(message);
    }

    @ExceptionHandler(MissingRequestHeaderException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public ApiResponse<Void> handleMissingHeader(MissingRequestHeaderException exception) {
        String header = exception.getHeaderName();
        if ("X-Admin-User-Id".equals(header)) {
            return ApiResponse.fail("管理员会话失效，请重新登录");
        }
        return ApiResponse.fail("缺少必要请求头：" + header);
    }

    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public ApiResponse<Void> handleTypeMismatch(MethodArgumentTypeMismatchException exception) {
        String name = exception.getName();
        if ("X-Admin-User-Id".equals(name) || "adminUserId".equals(name)) {
            return ApiResponse.fail("管理员会话无效，请重新登录");
        }
        return ApiResponse.fail("请求参数格式错误：" + name);
    }

    @ExceptionHandler(DataAccessException.class)
    @ResponseStatus(HttpStatus.INTERNAL_SERVER_ERROR)
    public ApiResponse<Void> handleDataAccess(DataAccessException exception) {
        Throwable root = exception.getMostSpecificCause();
        String detail = root.getMessage() != null ? root.getMessage() : exception.getMessage();
        log.error("Data access error: {}", detail, exception);
        if (detail.contains("Duplicate entry")) {
            if (detail.contains("uk_ae_vehicle_plate_no")) {
                return ApiResponse.fail("车牌号已存在，请更换后再保存");
            }
            return ApiResponse.fail("数据重复，保存失败");
        }
        if (detail.contains("Data too long for column 'value'")) {
            return ApiResponse.fail(
                    "字典配置值过长：请执行 db/legacy/fix_ae_dict_value_500.sql 扩展 ae_dict.value 字段，"
                            + "或缩短 Logo/图标地址（勿粘贴 base64 图片内容）"
            );
        }
        if (detail.contains("Unknown database")) {
            return ApiResponse.fail(
                    "数据库 51a_01 不存在，请在项目根目录执行：mysql -uroot -p < db/51a_01.sql（密码与 application.yml 中 root 密码一致）"
            );
        }
        return ApiResponse.fail(
                "数据库访问失败（请确认 MySQL 已启动、已执行 db/51a_01.sql 且账号密码与 application.yml 一致）。详情："
                        + detail
        );
    }

    @ExceptionHandler(ClientAbortException.class)
    public void handleClientAbort(ClientAbortException exception) {
        log.debug("Client closed connection before response completed: {}", exception.getMessage());
    }

    @ExceptionHandler(NoResourceFoundException.class)
    public Object handleNoResource(NoResourceFoundException exception, HttpServletRequest request) {
        String path = request != null ? request.getRequestURI() : "";
        if (isUploadAssetPath(path)) {
            log.debug("Upload file not found: {}", path);
            return ResponseEntity.notFound().build();
        }
        if (path.startsWith("/api/")) {
            log.warn("API resource not found: {}", path);
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(ApiResponse.fail("资源不存在"));
        }
        log.debug("Static resource not found: {}", path);
        return ResponseEntity.notFound().build();
    }

    @ExceptionHandler(Exception.class)
    public Object handleUnhandled(Exception exception, HttpServletRequest request, HttpServletResponse response) {
        if (isBenignClientDisconnect(exception)) {
            log.debug("Client disconnected: {}", exception.getMessage());
            return null;
        }
        if (response != null && response.isCommitted()) {
            log.debug("Response already committed, skip error body: {}", exception.getClass().getSimpleName());
            return null;
        }
        String path = request != null ? request.getRequestURI() : "";
        if (isUploadAssetPath(path)) {
            log.debug("Error while serving upload {}: {}", path, exception.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
        log.error("Unhandled server error", exception);
        String msg = exception.getMessage() != null ? exception.getMessage() : "(无 message)";
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(ApiResponse.fail("服务器内部错误：" + exception.getClass().getSimpleName() + " — " + msg));
    }

    private static boolean isUploadAssetPath(String path) {
        return path != null && path.startsWith("/api/uploads/");
    }

    private static boolean isBenignClientDisconnect(Throwable exception) {
        if (exception instanceof ClientAbortException) {
            return true;
        }
        for (Throwable current = exception; current != null; current = current.getCause()) {
            if (current instanceof ClientAbortException) {
                return true;
            }
            if (current instanceof IOException) {
                String message = current.getMessage();
                if (message != null) {
                    String lower = message.toLowerCase();
                    if (lower.contains("connection reset")
                            || lower.contains("broken pipe")
                            || lower.contains("中止了一个已建立的连接")
                            || lower.contains("software caused connection abort")) {
                        return true;
                    }
                }
            }
        }
        return false;
    }
}
