package com.sistek.sos.analysis_dashboard.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ChangeOwnPasswordDto {

    @NotBlank(
            message = "Mevcut şifre boş bırakılamaz"
    )
    private String currentPassword;

    @NotBlank(
            message = "Yeni şifre boş bırakılamaz"
    )
    @Size(
            min = 8,
            max = 100,
            message = "Yeni şifre 8 ile 100 karakter arasında olmalıdır"
    )
    private String newPassword;

    @NotBlank(
            message = "Yeni şifre tekrarı boş bırakılamaz"
    )
    private String confirmPassword;
}
