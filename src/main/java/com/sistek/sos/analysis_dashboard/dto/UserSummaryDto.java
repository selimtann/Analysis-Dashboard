package com.sistek.sos.analysis_dashboard.dto;

import com.sistek.sos.analysis_dashboard.entities.AppUser;
import com.sistek.sos.analysis_dashboard.entities.Role;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class UserSummaryDto {

    private Long id;
    private String username;
    private String fullName;
    private Role role;
    private boolean enabled;
    private LocalDateTime createdAt;

    // AppUser entity'sini parola hash'i icermeyen, ekranda guvenle kullanilabilir ozete cevirir.
    public static UserSummaryDto fromEntity(
            AppUser appUser
    ) {
        return new UserSummaryDto(
                appUser.getId(),
                appUser.getUsername(),
                appUser.getFullName(),
                appUser.getRole(),
                appUser.isEnabled(),
                appUser.getCreatedAt()
        );
    }
}
