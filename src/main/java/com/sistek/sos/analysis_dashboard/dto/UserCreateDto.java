package com.sistek.sos.analysis_dashboard.dto;

import com.sistek.sos.analysis_dashboard.entities.Role;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
public class UserCreateDto {

    @NotBlank(
            message = "Kullanıcı adı boş bırakılamaz"
    )
    @Size(
            min = 3,
            max = 50,
            message = "Kullanıcı adı 3 ile 50 karakter arasında olmalıdır"
    )
    @Pattern(
            regexp = "^[a-zA-Z0-9._-]+$",
            message = "Kullanıcı adı yalnızca harf, rakam, nokta, alt çizgi ve tire içerebilir"
    )
    private String username;

    @NotBlank(
            message = "Ad soyad boş bırakılamaz"
    )
    @Size(
            min = 2,
            max = 100,
            message = "Ad soyad 2 ile 100 karakter arasında olmalıdır"
    )
    private String fullName;

    @NotBlank(
            message = "Şifre boş bırakılamaz"
    )
    @Size(
            min = 8,
            max = 72,
            message = "Şifre 8 ile 72 karakter arasında olmalıdır"
    )
    private String password;

    @NotBlank(
            message = "Şifre tekrarı boş bırakılamaz"
    )
    private String confirmPassword;

    @NotNull(
            message = "Kullanıcı rolü seçilmelidir"
    )
    private Role role;

    private boolean enabled = true;
}