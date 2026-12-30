package com.learnclass.common;

import jakarta.persistence.PersistenceException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.DataAccessResourceFailureException;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.dao.OptimisticLockingFailureException;
import org.springframework.dao.TransientDataAccessException;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.orm.jpa.JpaSystemException;
import org.springframework.transaction.CannotCreateTransactionException;
import org.springframework.transaction.TransactionSystemException;
import org.springframework.web.HttpMediaTypeNotAcceptableException;
import org.springframework.web.HttpMediaTypeNotSupportedException;
import org.springframework.web.HttpRequestMethodNotSupportedException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.multipart.MaxUploadSizeExceededException;
import org.springframework.web.multipart.MultipartException;
import org.springframework.web.multipart.support.MissingServletRequestPartException;
import org.springframework.web.servlet.NoHandlerFoundException;
import org.springframework.web.servlet.resource.NoResourceFoundException;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import com.learnclass.config.JacksonConfig.NulCharacterException;
import com.learnclass.storage.FileStorageException;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Global exception handler — produces unified error body per Spec §10.2.
 * Every handler presets JSON (SUP-03): otherwise Spring negotiates the error body against the request's Accept
 * header, fails to write it, and the real error is lost.
 */
@RestControllerAdvice
public class GlobalExceptionHandler {

    private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    /** Business exceptions (409 conflict, 400 validation, etc.) */
    @ExceptionHandler(BusinessException.class)
    public ResponseEntity<ApiError> handleBusiness(BusinessException ex) {
        return ResponseEntity.status(ex.status())
                .contentType(MediaType.APPLICATION_JSON)
                .body(ApiError.of(ex.status(), ex.errorCode(), ex.getMessage(), ex.fieldErrors()));
    }

    /** Bean Validation errors → 400 with fieldErrors (Spec §10.2) */
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ApiError> handleValidation(MethodArgumentNotValidException ex) {
        Map<String, String> fieldErrors = new LinkedHashMap<>();
        ex.getBindingResult().getFieldErrors().forEach(fe ->
                fieldErrors.putIfAbsent(fe.getField(), fe.getDefaultMessage()));
        return ResponseEntity.badRequest()
                .contentType(MediaType.APPLICATION_JSON)
                .body(ApiError.of(400, "VALIDATION_ERROR", "Dữ liệu đầu vào không hợp lệ", fieldErrors));
    }

    /** Invalid typed query, path or multipart parameters are client input errors. */
    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ResponseEntity<ApiError> handleTypeMismatch(MethodArgumentTypeMismatchException ex) {
        return ResponseEntity.badRequest().contentType(MediaType.APPLICATION_JSON).body(ApiError.of(400, "VALIDATION_ERROR",
                "Dữ liệu đầu vào không hợp lệ", Map.of(ex.getName(), "Định dạng không hợp lệ")));
    }

    /** Duplicate username race → unique constraint violation → 400/409 (AC-AU-01) */
    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<ApiError> handleDataIntegrity(DataIntegrityViolationException ex) {
        String msg = ex.getMessage();
        if (msg != null && msg.contains("uq_users_username")) {
            Map<String, String> fe = Map.of("username", "Tên đăng nhập đã tồn tại");
            return ResponseEntity.badRequest()
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(ApiError.of(400, "VALIDATION_ERROR", "Tên đăng nhập đã tồn tại", fe));
        }
        log.error("Data integrity violation", ex);
        return ResponseEntity.status(HttpStatus.CONFLICT)
                .contentType(MediaType.APPLICATION_JSON)
                .body(ApiError.of(409, "CONFLICT", "Xung đột dữ liệu"));
    }

    /** Route không tồn tại → 404 theo §10.2 (tránh bị catch-all nuốt thành 500) */
    @ExceptionHandler({NoHandlerFoundException.class, NoResourceFoundException.class})
    public ResponseEntity<ApiError> handleNotFound(Exception ex) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .contentType(MediaType.APPLICATION_JSON)
                .body(ApiError.of(404, "NOT_FOUND", "Không tìm thấy tài nguyên"));
    }

    /** Sai phương thức HTTP → 405 Method Not Allowed (tránh bị catch-all nuốt thành 500) */
    @ExceptionHandler(HttpRequestMethodNotSupportedException.class)
    public ResponseEntity<ApiError> handleMethodNotAllowed(HttpRequestMethodNotSupportedException ex) {
        return ResponseEntity.status(HttpStatus.METHOD_NOT_ALLOWED)
                .contentType(MediaType.APPLICATION_JSON)
                .body(ApiError.of(405, "METHOD_NOT_ALLOWED", "Phương thức HTTP không được hỗ trợ"));
    }

    /** Content-Type không được endpoint hỗ trợ → 415 */
    @ExceptionHandler(HttpMediaTypeNotSupportedException.class)
    public ResponseEntity<ApiError> handleUnsupportedMediaType(HttpMediaTypeNotSupportedException ex) {
        return ResponseEntity.status(HttpStatus.UNSUPPORTED_MEDIA_TYPE)
                .contentType(MediaType.APPLICATION_JSON)
                .body(ApiError.of(415, "UNSUPPORTED_MEDIA_TYPE", "Content-Type không được hỗ trợ"));
    }

    /** Accept không được hỗ trợ → 406 */
    @ExceptionHandler(HttpMediaTypeNotAcceptableException.class)
    public ResponseEntity<ApiError> handleNotAcceptable(HttpMediaTypeNotAcceptableException ex) {
        return ResponseEntity.status(HttpStatus.NOT_ACCEPTABLE)
                .contentType(MediaType.APPLICATION_JSON)
                .body(ApiError.of(406, "NOT_ACCEPTABLE", "Định dạng phản hồi yêu cầu không được hỗ trợ"));
    }

    /** Thiếu tham số bắt buộc → 400 kèm tên tham số */
    @ExceptionHandler(MissingServletRequestParameterException.class)
    public ResponseEntity<ApiError> handleMissingParameter(MissingServletRequestParameterException ex) {
        return missingInput(ex.getParameterName());
    }

    /** Thiếu part multipart bắt buộc → 400 kèm tên part */
    @ExceptionHandler(MissingServletRequestPartException.class)
    public ResponseEntity<ApiError> handleMissingPart(MissingServletRequestPartException ex) {
        return missingInput(ex.getRequestPartName());
    }

    private static ResponseEntity<ApiError> missingInput(String name) {
        return ResponseEntity.badRequest().contentType(MediaType.APPLICATION_JSON).body(ApiError.of(400, "VALIDATION_ERROR",
                "Dữ liệu đầu vào không hợp lệ", Map.of(name, "Thiếu trường bắt buộc")));
    }

    /** Multipart hỏng → 400. File quá lớn là lớp con và vẫn đi vào handler 413 bên dưới. */
    @ExceptionHandler(MultipartException.class)
    public ResponseEntity<ApiError> handleMalformedMultipart(MultipartException ex) {
        return ResponseEntity.badRequest()
                .contentType(MediaType.APPLICATION_JSON)
                .body(ApiError.of(400, "BAD_REQUEST", "Dữ liệu multipart không hợp lệ"));
    }

    /** JSON hỏng hoặc sai kiểu → 400; ký tự NUL trong chuỗi → 400 kèm tên trường (KT-007) */
    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<ApiError> handleUnreadable(HttpMessageNotReadableException ex) {
        if (ex.getCause() instanceof NulCharacterException nul) {
            return ResponseEntity.badRequest().contentType(MediaType.APPLICATION_JSON).body(ApiError.of(400, "VALIDATION_ERROR",
                    "Dữ liệu đầu vào không hợp lệ", Map.of(nul.fieldName(), "Định dạng không hợp lệ")));
        }
        return ResponseEntity.badRequest()
                .contentType(MediaType.APPLICATION_JSON)
                .body(ApiError.of(400, "BAD_REQUEST", "JSON không hợp lệ"));
    }

    /** KT-001: dòng đã bị transaction khác sửa hoặc xóa giữa lúc đọc và lúc ghi → 409, không phải DB ngừng phục vụ. */
    @ExceptionHandler(OptimisticLockingFailureException.class)
    public ResponseEntity<ApiError> handleWriteConflict(Exception ex) {
        log.warn("Concurrent write conflict: {}", ex.getMessage());
        return ResponseEntity.status(HttpStatus.CONFLICT)
                .contentType(MediaType.APPLICATION_JSON)
                .body(ApiError.of(409, "CONFLICT", "Xung đột dữ liệu"));
    }

    /**
     * SUP-23 / QA-06: Chỉ lỗi hạ tầng hoặc tạm thời của DB mới trả 503.
     * Lỗi lập trình/SQL không tạm thời (BadSqlGrammarException, InvalidDataAccessApiUsageException, ...)
     * rơi về handler 500 bên dưới.
     */
    @ExceptionHandler({
            DataAccessResourceFailureException.class,
            TransientDataAccessException.class,
            CannotCreateTransactionException.class
    })
    public ResponseEntity<ApiError> handleDatabaseUnavailable(Exception ex) {
        return databaseUnavailable(ex);
    }

    /** TransactionSystemException / JpaSystemException / PersistenceException chỉ trả 503 khi nguyên nhân gốc là kết nối/tạm thời. */
    @ExceptionHandler({TransactionSystemException.class, JpaSystemException.class, PersistenceException.class})
    public ResponseEntity<ApiError> handleTransactionOrPersistenceFailure(Exception ex) {
        if (DatabaseExceptions.isWriteConflict(ex)) {
            return handleWriteConflict(ex);
        }
        if (DatabaseExceptions.isDatabaseUnavailable(ex)) {
            return databaseUnavailable(ex);
        }
        return handleAll(ex);
    }

    private ResponseEntity<ApiError> databaseUnavailable(Exception ex) {
        log.error("Database unavailable", ex);
        return ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE)
                .contentType(MediaType.APPLICATION_JSON)
                .body(ApiError.of(503, "SERVICE_UNAVAILABLE", "Dịch vụ tạm thời không khả dụng, vui lòng thử lại sau"));
    }

    /** File validation → 400 or 413 (Spec §5.3, §10.2); lỗi ghi đĩa → 500 STORAGE_ERROR (SUP-12) */
    @ExceptionHandler(FileStorageException.class)
    public ResponseEntity<ApiError> handleFileStorage(FileStorageException ex) {
        if (ex.status() == 500) {
            log.error("File storage failure", ex);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(ApiError.of(500, "STORAGE_ERROR", ex.getMessage()));
        }
        String code = ex.status() == 413 ? "PAYLOAD_TOO_LARGE" : "VALIDATION_ERROR";
        return ResponseEntity.status(ex.status())
                .contentType(MediaType.APPLICATION_JSON)
                .body(ApiError.of(ex.status(), code, ex.getMessage(), Map.of("file", ex.getMessage())));
    }

    /** Spring multipart cap exceeded (> 10MB) → 413 (Spec §10.2, §5.3) */
    @ExceptionHandler(MaxUploadSizeExceededException.class)
    public ResponseEntity<ApiError> handleMaxUploadSize(MaxUploadSizeExceededException ex) {
        String msg = "File vượt quá dung lượng tối đa 10 MB (10,485,760 bytes)";
        return ResponseEntity.status(HttpStatus.PAYLOAD_TOO_LARGE)
                .contentType(MediaType.APPLICATION_JSON)
                .body(ApiError.of(413, "PAYLOAD_TOO_LARGE", msg, Map.of("file", msg)));
    }

    /** Catch-all → 500 */
    @ExceptionHandler(Exception.class)
    public ResponseEntity<ApiError> handleAll(Exception ex) {
        log.error("Unhandled exception", ex);
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .contentType(MediaType.APPLICATION_JSON)
                .body(ApiError.of(500, "INTERNAL_ERROR", "Lỗi hệ thống"));
    }
}
