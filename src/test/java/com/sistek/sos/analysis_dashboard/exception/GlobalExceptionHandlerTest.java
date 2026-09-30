package com.sistek.sos.analysis_dashboard.exception;

import com.sistek.sos.analysis_dashboard.dto.ApiResponse;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class GlobalExceptionHandlerTest {

    private final GlobalExceptionHandler handler =
            new GlobalExceptionHandler();

    // ResourceNotFoundException hatasinin 404 ApiResponse olarak dondugunu dogrular.
    @Test
    void handleResourceNotFoundReturnsNotFoundResponse() {
        ResponseEntity<ApiResponse<Void>> response =
                handler.handleResourceNotFound(
                        new ResourceNotFoundException(
                                "PLC not found"
                        )
                );

        assertThat(response.getStatusCode())
                .isEqualTo(HttpStatus.NOT_FOUND);

        assertThat(response.getBody())
                .isNotNull();

        assertThat(response.getBody().isSuccess())
                .isFalse();

        assertThat(response.getBody().getError())
                .isEqualTo("PLC not found");
    }

    // InvalidParameterException hatasinin 400 ApiResponse olarak dondugunu dogrular.
    @Test
    void handleInvalidParameterReturnsBadRequestResponse() {
        ResponseEntity<ApiResponse<Void>> response =
                handler.handleInvalidParameter(
                        new InvalidParameterException(
                                "Invalid page"
                        )
                );

        assertThat(response.getStatusCode())
                .isEqualTo(HttpStatus.BAD_REQUEST);

        assertThat(response.getBody())
                .isNotNull();

        assertThat(response.getBody().isSuccess())
                .isFalse();

        assertThat(response.getBody().getError())
                .isEqualTo("Invalid page");
    }

    // Tip uyusmazligi hatasinin parametre adini iceren guvenli 400 mesaji dondugunu dogrular.
    @Test
    void handleTypeMismatchReturnsParameterNameInBadRequestResponse() {
        MethodArgumentTypeMismatchException exception =
                mock(MethodArgumentTypeMismatchException.class);

        when(exception.getName())
                .thenReturn("page");

        ResponseEntity<ApiResponse<Void>> response =
                handler.handleTypeMismatch(exception);

        assertThat(response.getStatusCode())
                .isEqualTo(HttpStatus.BAD_REQUEST);

        assertThat(response.getBody())
                .isNotNull();

        assertThat(response.getBody().isSuccess())
                .isFalse();

        assertThat(response.getBody().getError())
                .isEqualTo("Invalid value for parameter: page");
    }

    // Beklenmeyen hatalarin ic detay sizdirmeden generic 500 mesaji dondugunu dogrular.
    @Test
    void handleUnexpectedErrorReturnsGenericInternalServerError() {
        ResponseEntity<ApiResponse<Void>> response =
                handler.handleUnexpectedError(
                        new RuntimeException(
                                "database password leaked"
                        )
                );

        assertThat(response.getStatusCode())
                .isEqualTo(HttpStatus.INTERNAL_SERVER_ERROR);

        assertThat(response.getBody())
                .isNotNull();

        assertThat(response.getBody().isSuccess())
                .isFalse();

        assertThat(response.getBody().getError())
                .isEqualTo("An unexpected error occurred");
    }
}
