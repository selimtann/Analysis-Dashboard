package com.sistek.sos.analysis_dashboard.services;

import com.sistek.sos.analysis_dashboard.dto.ChangeOwnPasswordDto;
import com.sistek.sos.analysis_dashboard.dto.UserCreateDto;
import com.sistek.sos.analysis_dashboard.dto.UserPasswordResetDto;
import com.sistek.sos.analysis_dashboard.dto.UserSummaryDto;
import com.sistek.sos.analysis_dashboard.dto.UserUpdateDto;
import com.sistek.sos.analysis_dashboard.entities.AppUser;
import com.sistek.sos.analysis_dashboard.entities.Role;
import com.sistek.sos.analysis_dashboard.entities.SecurityEventType;
import com.sistek.sos.analysis_dashboard.exception.InvalidParameterException;
import com.sistek.sos.analysis_dashboard.exception.ResourceNotFoundException;
import com.sistek.sos.analysis_dashboard.repositories.AppUserRepository;
import org.springframework.data.domain.Sort;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Locale;
import java.util.Objects;

@Service
public class AppUserService {

    private final AppUserRepository appUserRepository;
    private final PasswordEncoder passwordEncoder;
    private final SecurityLogService securityLogService;

    public AppUserService(
            AppUserRepository appUserRepository,
            PasswordEncoder passwordEncoder,
            SecurityLogService securityLogService
    ) {
        this.appUserRepository = appUserRepository;
        this.passwordEncoder = passwordEncoder;
        this.securityLogService = securityLogService;
    }

    // Tum kullanicilari ada gore siralar ve parola icermeyen UserSummaryDto listesine cevirir.
    public List<UserSummaryDto> getAllUsers() {

        return appUserRepository
                .findAll(
                        Sort.by(
                                Sort.Direction.ASC,
                                "username"
                        )
                )
                .stream()
                .map(UserSummaryDto::fromEntity)
                .toList();
    }

    // app_user tablosundaki toplam kullanici sayisini dondurur.
    public long getUserCount() {
        return appUserRepository.count();
    }

    // Duzenleme ekranini doldurmak icin kullaniciyi UserUpdateDto olarak getirir.
    public UserUpdateDto getUserForUpdate(
            Long userId
    ) {
        AppUser appUser = findUserById(userId);

        return UserUpdateDto.fromEntity(appUser);
    }

    // Parola sifirlama ekranina kullanici kimligi ve adini tasiyan bos bir form DTO'su hazirlar.
    public UserPasswordResetDto getUserForPasswordReset(
            Long userId
    ) {
        AppUser appUser = findUserById(userId);

        return new UserPasswordResetDto(
                appUser.getId(),
                appUser.getUsername(),
                "",
                ""
        );
    }

    // Yeni kullaniciyi normalize eder, parolasini BCrypt ile saklar ve guvenlik olayi yazar.
    @Transactional
    public UserSummaryDto createUser(
            UserCreateDto userCreateDto
    ) {
        if (userCreateDto == null) {
            throw new InvalidParameterException(
                    "Kullanıcı bilgileri boş olamaz"
            );
        }

        String normalizedUsername =
                normalizeUsername(
                        userCreateDto.getUsername()
                );

        String normalizedFullName =
                normalizeFullName(
                        userCreateDto.getFullName()
                );

        if (normalizedUsername.isBlank()) {
            throw new InvalidParameterException(
                    "Kullanıcı adı boş olamaz"
            );
        }

        if (normalizedFullName.isBlank()) {
            throw new InvalidParameterException(
                    "Ad soyad boş olamaz"
            );
        }

        if (!Objects.equals(
                userCreateDto.getPassword(),
                userCreateDto.getConfirmPassword()
        )) {
            throw new InvalidParameterException(
                    "Şifre ve şifre tekrarı aynı olmalıdır"
            );
        }

        if (userCreateDto.getRole() == null) {
            throw new InvalidParameterException(
                    "Kullanıcı rolü seçilmelidir"
            );
        }

        if (appUserRepository.existsByUsername(
                normalizedUsername
        )) {
            throw new InvalidParameterException(
                    "Bu kullanıcı adı zaten kullanılmaktadır"
            );
        }

        AppUser appUser = new AppUser();

        appUser.setUsername(normalizedUsername);
        appUser.setFullName(normalizedFullName);

        appUser.setPassword(
                passwordEncoder.encode(
                        userCreateDto.getPassword()
                )
        );

        appUser.setRole(
                userCreateDto.getRole()
        );

        appUser.setEnabled(
                userCreateDto.isEnabled()
        );

        /*
         * Admin tarafından verilen ilk şifre geçicidir.
         * Web kullanıcısı ilk girişinde kendi şifresini
         * değiştirmek zorunda olacaktır.
         */
        appUser.setMustChangePassword(true);

        AppUser savedUser =
                appUserRepository.save(appUser);

        securityLogService.saveLog(
                SecurityEventType.USER_CREATED,
                getAuthenticatedUsername(),
                savedUser.getUsername(),
                "Yeni kullanıcı oluşturuldu. Rol: "
                        + savedUser.getRole().name(),
                null
        );

        return UserSummaryDto.fromEntity(savedUser);
    }

    // Kullanici rol ve durum degisikliklerini guvenlik kurallariyla denetleyip kaydeder.
    @Transactional
    public UserSummaryDto updateUser(
            Long userId,
            UserUpdateDto userUpdateDto,
            String currentUsername
    ) {
        if (userUpdateDto == null) {
            throw new InvalidParameterException(
                    "Kullanıcı bilgileri boş olamaz"
            );
        }

        if (userUpdateDto.getId() != null
                && !Objects.equals(
                userId,
                userUpdateDto.getId()
        )) {
            throw new InvalidParameterException(
                    "Kullanıcı ID bilgileri uyuşmuyor"
            );
        }

        AppUser appUser = findUserById(userId);

        String normalizedFullName =
                normalizeFullName(
                        userUpdateDto.getFullName()
                );

        if (normalizedFullName.isBlank()) {
            throw new InvalidParameterException(
                    "Ad soyad boş olamaz"
            );
        }

        if (userUpdateDto.getRole() == null) {
            throw new InvalidParameterException(
                    "Kullanıcı rolü seçilmelidir"
            );
        }

        boolean isCurrentUser =
                appUser.getUsername().equalsIgnoreCase(
                        currentUsername
                );

        boolean roleWillChange =
                appUser.getRole()
                        != userUpdateDto.getRole();

        boolean willBeDisabled =
                appUser.isEnabled()
                        && !userUpdateDto.isEnabled();

        boolean activeAdminWillLoseAdminAccess =
                appUser.getRole() == Role.ADMIN
                        && appUser.isEnabled()
                        && (
                        userUpdateDto.getRole() != Role.ADMIN
                                || !userUpdateDto.isEnabled()
                );

        if (isCurrentUser && roleWillChange) {
            throw new InvalidParameterException(
                    "Kendi rolünüzü değiştiremezsiniz"
            );
        }

        if (isCurrentUser && willBeDisabled) {
            throw new InvalidParameterException(
                    "Kendi hesabınızı pasif duruma getiremezsiniz"
            );
        }

        if (activeAdminWillLoseAdminAccess) {
            validateAnotherActiveAdminExists();
        }

        appUser.setFullName(normalizedFullName);
        appUser.setRole(userUpdateDto.getRole());
        appUser.setEnabled(userUpdateDto.isEnabled());

        AppUser updatedUser =
                appUserRepository.save(appUser);

        securityLogService.saveLog(
                SecurityEventType.USER_UPDATED,
                normalizeUsername(currentUsername),
                updatedUser.getUsername(),
                "Kullanıcı bilgileri güncellendi. Rol: "
                        + updatedUser.getRole().name()
                        + ", hesap durumu: "
                        + (
                        updatedUser.isEnabled()
                                ? "AKTİF"
                                : "PASİF"
                ),
                null
        );

        return UserSummaryDto.fromEntity(updatedUser);
    }

    /*
     * ADMIN tarafından herhangi bir kullanıcının
     * şifresini sıfırlamak için kullanılır.
     */
    @Transactional
    public UserSummaryDto resetUserPassword(
            Long userId,
            UserPasswordResetDto passwordResetDto
    ) {
        if (passwordResetDto == null) {
            throw new InvalidParameterException(
                    "Şifre bilgileri boş olamaz"
            );
        }

        if (passwordResetDto.getId() != null
                && !Objects.equals(
                userId,
                passwordResetDto.getId()
        )) {
            throw new InvalidParameterException(
                    "Kullanıcı ID bilgileri uyuşmuyor"
            );
        }

        AppUser appUser = findUserById(userId);

        String newPassword =
                passwordResetDto.getNewPassword();

        String confirmPassword =
                passwordResetDto.getConfirmPassword();

        validateNewPassword(
                newPassword,
                confirmPassword
        );

        if (passwordEncoder.matches(
                newPassword,
                appUser.getPassword()
        )) {
            throw new InvalidParameterException(
                    "Yeni şifre mevcut şifreyle aynı olamaz"
            );
        }

        appUser.setPassword(
                passwordEncoder.encode(
                        newPassword
                )
        );

        /*
         * Admin tarafından belirlenen yeni şifre geçicidir.
         * Kullanıcı bir sonraki web girişinde kendi
         * şifresini değiştirmek zorunda olacaktır.
         */
        appUser.setMustChangePassword(true);

        AppUser updatedUser =
                appUserRepository.save(appUser);

        securityLogService.saveLog(
                SecurityEventType.PASSWORD_RESET_BY_ADMIN,
                getAuthenticatedUsername(),
                updatedUser.getUsername(),
                "Kullanıcı şifresi yönetici tarafından sıfırlandı",
                null
        );

        return UserSummaryDto.fromEntity(updatedUser);
    }

    /*
     * Giriş yapmış ADMIN veya USER hesabının
     * yalnızca kendi şifresini değiştirmesini sağlar.
     */
    @Transactional
    public UserSummaryDto changeOwnPassword(
            String currentUsername,
            ChangeOwnPasswordDto changeOwnPasswordDto
    ) {
        if (changeOwnPasswordDto == null) {
            throw new InvalidParameterException(
                    "Şifre bilgileri boş olamaz"
            );
        }

        String normalizedUsername =
                normalizeUsername(currentUsername);

        if (normalizedUsername.isBlank()) {
            throw new InvalidParameterException(
                    "Oturum açmış kullanıcı bilgisi bulunamadı"
            );
        }

        AppUser appUser =
                appUserRepository
                        .findByUsername(normalizedUsername)
                        .orElseThrow(() ->
                                new ResourceNotFoundException(
                                        "Kullanıcı bulunamadı: "
                                                + normalizedUsername
                                )
                        );

        String currentPassword =
                changeOwnPasswordDto.getCurrentPassword();

        String newPassword =
                changeOwnPasswordDto.getNewPassword();

        String confirmPassword =
                changeOwnPasswordDto.getConfirmPassword();

        if (currentPassword == null
                || currentPassword.isBlank()) {
            throw new InvalidParameterException(
                    "Mevcut şifre boş bırakılamaz"
            );
        }

        if (!passwordEncoder.matches(
                currentPassword,
                appUser.getPassword()
        )) {
            throw new InvalidParameterException(
                    "Mevcut şifre hatalı"
            );
        }

        validateNewPassword(
                newPassword,
                confirmPassword
        );

        if (passwordEncoder.matches(
                newPassword,
                appUser.getPassword()
        )) {
            throw new InvalidParameterException(
                    "Yeni şifre mevcut şifreyle aynı olamaz"
            );
        }

        appUser.setPassword(
                passwordEncoder.encode(
                        newPassword
                )
        );

        /*
         * Kullanıcı kendi şifresini başarıyla belirlediği
         * için zorunlu şifre değiştirme durumu kaldırılır.
         */
        appUser.setMustChangePassword(false);

        AppUser updatedUser =
                appUserRepository.save(appUser);

        securityLogService.saveLog(
                SecurityEventType.PASSWORD_CHANGED,
                normalizedUsername,
                normalizedUsername,
                "Kullanıcı kendi şifresini değiştirdi",
                null
        );

        return UserSummaryDto.fromEntity(updatedUser);
    }

    // Hedef hesabin aktiflik durumunu tersine cevirir; kendi hesabi ve son admin icin koruma uygular.
    @Transactional
    public UserSummaryDto toggleUserStatus(
            Long userId,
            String currentUsername
    ) {
        AppUser appUser = findUserById(userId);

        if (appUser.getUsername().equalsIgnoreCase(
                currentUsername
        )) {
            throw new InvalidParameterException(
                    "Kendi hesabınızı pasif duruma getiremezsiniz"
            );
        }

        boolean willBeDisabled =
                appUser.isEnabled();

        if (willBeDisabled
                && appUser.getRole() == Role.ADMIN) {
            validateAnotherActiveAdminExists();
        }

        appUser.setEnabled(
                !appUser.isEnabled()
        );

        AppUser updatedUser =
                appUserRepository.save(appUser);

        securityLogService.saveLog(
                SecurityEventType.USER_STATUS_CHANGED,
                normalizeUsername(currentUsername),
                updatedUser.getUsername(),
                "Kullanıcı hesabı "
                        + (
                        updatedUser.isEnabled()
                                ? "aktif duruma getirildi"
                                : "pasif duruma getirildi"
                ),
                null
        );

        return UserSummaryDto.fromEntity(updatedUser);
    }

    // Zorunlu kullanici kimligini dogrular ve bulunamayan kayit icin alan odakli hata uretir.
    private AppUser findUserById(
            Long userId
    ) {
        if (userId == null) {
            throw new InvalidParameterException(
                    "Kullanıcı ID boş olamaz"
            );
        }

        return appUserRepository
                .findById(userId)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Kullanıcı bulunamadı: " + userId
                        )
                );
    }

    // Rol veya durum degisikligi sonrasinda sistemde en az bir aktif admin kalmasini garanti eder.
    private void validateAnotherActiveAdminExists() {

        long activeAdminCount =
                appUserRepository
                        .countByRoleAndEnabledTrue(
                                Role.ADMIN
                        );

        if (activeAdminCount <= 1) {
            throw new InvalidParameterException(
                    "Sistemdeki son aktif adminin rolü değiştirilemez veya hesabı pasif yapılamaz"
            );
        }
    }

    // Yeni parolanin bos olmadigini, uzunlugunu ve tekrar alaniyla esitligini dogrular.
    private void validateNewPassword(
            String newPassword,
            String confirmPassword
    ) {
        if (newPassword == null
                || newPassword.isBlank()) {
            throw new InvalidParameterException(
                    "Yeni şifre boş bırakılamaz"
            );
        }

        if (newPassword.length() < 8
                || newPassword.length() > 100) {
            throw new InvalidParameterException(
                    "Yeni şifre 8 ile 100 karakter arasında olmalıdır"
            );
        }

        if (!Objects.equals(
                newPassword,
                confirmPassword
        )) {
            throw new InvalidParameterException(
                    "Yeni şifre ve şifre tekrarı aynı olmalıdır"
            );
        }
    }

    // Kullanici adlarini tutarli karsilastirma ve saklama icin trim edip kucuk harfe cevirir.
    private String normalizeUsername(
            String username
    ) {
        if (username == null) {
            return "";
        }

        return username
                .trim()
                .toLowerCase(Locale.ROOT);
    }

    // Guvenlik baglamindaki aktif kullaniciyi bulur; HTTP istegi disinda calisiyorsa system dondurur.
    private String getAuthenticatedUsername() {
        Authentication authentication =
                SecurityContextHolder
                        .getContext()
                        .getAuthentication();

        if (authentication == null
                || !authentication.isAuthenticated()
                || authentication.getName() == null
                || authentication.getName().isBlank()
                || "anonymousUser".equals(
                authentication.getName()
        )) {
            return "system";
        }

        return normalizeUsername(
                authentication.getName()
        );
    }

    // Ad soyad alaninin bas ve son bosluklarini temizler; null degeri bos metne cevirir.
    private String normalizeFullName(
            String fullName
    ) {
        if (fullName == null) {
            return "";
        }

        return fullName.trim();
    }
}
