package com.sistek.sos.analysis_dashboard.util;

import com.sistek.sos.analysis_dashboard.exception.InvalidParameterException;

public final class ApiValidation {

    private ApiValidation() {
    }

    // REST API sayfa numarasi ve sayfa boyutunun desteklenen sinirlar icinde oldugunu dogrular.
    public static void validatePagination(
            int page,
            int size
    ) {
        if (page < 0) {
            throw new InvalidParameterException(
                    "Page must be greater than or equal to 0"
            );
        }

        if (size < 1 || size > 100) {
            throw new InvalidParameterException(
                    "Size must be between 1 and 100"
            );
        }
    }

    // Path veya query parametresi olarak gelen zorunlu metnin bos olmadigini dogrular.
    public static void validateNotBlank(
            String value,
            String parameterName
    ) {
        if (value == null || value.trim().isEmpty()) {
            throw new InvalidParameterException(
                    parameterName + " must not be blank"
            );
        }
    }
}
