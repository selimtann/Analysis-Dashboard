package com.sistek.sos.analysis_dashboard.dto;

import com.sistek.sos.analysis_dashboard.entities.AppUser;
import com.sistek.sos.analysis_dashboard.entities.Role;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class UserUpdateDto {

    private Long id;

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

    @NotNull(
            message = "Kullanıcı rolü seçilmelidir"
    )
    private Role role;

    private boolean enabled;

    // Duzenleme formunu mevcut kullanici bilgileriyle doldurmak icin entity'den DTO olusturur.
    public static UserUpdateDto fromEntity(
            AppUser appUser
    ) {
        return new UserUpdateDto(
                appUser.getId(),
                appUser.getUsername(),
                appUser.getFullName(),
                appUser.getRole(),
                appUser.isEnabled()
        );
    }
}
