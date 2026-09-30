package com.sistek.sos.analysis_dashboard.util;

import com.sistek.sos.analysis_dashboard.exception.InvalidParameterException;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThatCode;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class ApiValidationTest {

    // Gecerli page ve size sinir degerlerinin kabul edildigini dogrular.
    @Test
    void validatePaginationAcceptsValidBounds() {
        assertThatCode(() ->
                ApiValidation.validatePagination(
                        0,
                        1
                )
        )
                .doesNotThrowAnyException();

        assertThatCode(() ->
                ApiValidation.validatePagination(
                        5,
                        100
                )
        )
                .doesNotThrowAnyException();
    }

    // Negatif page degerinin InvalidParameterException firlattigini dogrular.
    @Test
    void validatePaginationRejectsNegativePage() {
        assertThatThrownBy(() ->
                ApiValidation.validatePagination(
                        -1,
                        20
                )
        )
                .isInstanceOf(InvalidParameterException.class)
                .hasMessage("Page must be greater than or equal to 0");
    }

    // Sifirdan kucuk veya sifir size degerinin reddedildigini dogrular.
    @Test
    void validatePaginationRejectsTooSmallSize() {
        assertThatThrownBy(() ->
                ApiValidation.validatePagination(
                        0,
                        0
                )
        )
                .isInstanceOf(InvalidParameterException.class)
                .hasMessage("Size must be between 1 and 100");
    }

    // 100'den buyuk size degerinin reddedildigini dogrular.
    @Test
    void validatePaginationRejectsTooLargeSize() {
        assertThatThrownBy(() ->
                ApiValidation.validatePagination(
                        0,
                        101
                )
        )
                .isInstanceOf(InvalidParameterException.class)
                .hasMessage("Size must be between 1 and 100");
    }

    // Dolu path veya query parametresinin kabul edildigini dogrular.
    @Test
    void validateNotBlankAcceptsNonBlankValue() {
        assertThatCode(() ->
                ApiValidation.validateNotBlank(
                        " PLC-1 ",
                        "plcId"
                )
        )
                .doesNotThrowAnyException();
    }

    // Null parametrenin alan adiyla birlikte reddedildigini dogrular.
    @Test
    void validateNotBlankRejectsNullValue() {
        assertThatThrownBy(() ->
                ApiValidation.validateNotBlank(
                        null,
                        "lineId"
                )
        )
                .isInstanceOf(InvalidParameterException.class)
                .hasMessage("lineId must not be blank");
    }

    // Sadece bosluk iceren parametrenin alan adiyla birlikte reddedildigini dogrular.
    @Test
    void validateNotBlankRejectsWhitespaceValue() {
        assertThatThrownBy(() ->
                ApiValidation.validateNotBlank(
                        "   ",
                        "barcode"
                )
        )
                .isInstanceOf(InvalidParameterException.class)
                .hasMessage("barcode must not be blank");
    }
}
