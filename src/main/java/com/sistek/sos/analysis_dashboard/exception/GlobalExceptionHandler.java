package com.sistek.sos.analysis_dashboard.exception;

import com.sistek.sos.analysis_dashboard.dto.ApiResponse;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

@RestControllerAdvice(
        basePackages =
                "com.sistek.sos.analysis_dashboard.controllers.api"
)
public class GlobalExceptionHandler {

    // Serviste bulunamayan bir API kaynagini standart hata zarfi ile HTTP 404'e cevirir.
    @ExceptionHandler(ResourceNotFoundException.class)
    public ResponseEntity<ApiResponse<Void>> handleResourceNotFound(
            ResourceNotFoundException exception
    ) {
        return ResponseEntity
                .status(HttpStatus.NOT_FOUND)
                .body(
                        ApiResponse.<Void>error(
                                exception.getMessage()
                        )
                );
    }

    // Uygulamanin bilincli parametre dogrulama hatalarini HTTP 400 olarak dondurur.
    @ExceptionHandler(InvalidParameterException.class)
    public ResponseEntity<ApiResponse<Void>> handleInvalidParameter(
            InvalidParameterException exception
    ) {
        return ResponseEntity
                .status(HttpStatus.BAD_REQUEST)
                .body(
                        ApiResponse.<Void>error(
                                exception.getMessage()
                        )
                );
    }

    // page=abc gibi Spring'in tipe ceviremedigi parametreleri guvenli HTTP 400 mesajina cevirir.
    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ResponseEntity<ApiResponse<Void>> handleTypeMismatch(
            MethodArgumentTypeMismatchException exception
    ) {
        String parameterName = exception.getName();

        return ResponseEntity
                .status(HttpStatus.BAD_REQUEST)
                .body(
                        ApiResponse.<Void>error(
                                "Invalid value for parameter: "
                                        + parameterName
                        )
                );
    }

    // Beklenmeyen API hatalarinda ic ayrintilari sizdirmadan genel HTTP 500 cevabi uretir.
    @ExceptionHandler(Exception.class)
    public ResponseEntity<ApiResponse<Void>> handleUnexpectedError(
            Exception exception
    ) {
        return ResponseEntity
                .status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(
                        ApiResponse.<Void>error(
                                "An unexpected error occurred"
                        )
                );
    }
}
