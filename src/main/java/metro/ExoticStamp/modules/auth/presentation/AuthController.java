package metro.ExoticStamp.modules.auth.presentation;

import metro.ExoticStamp.modules.auth.application.AuthCommandService;
import metro.ExoticStamp.modules.auth.application.command.ForgotPasswordCommand;
import metro.ExoticStamp.modules.auth.application.command.LoginCommand;
import metro.ExoticStamp.modules.auth.application.command.RefreshTokenCommand;
import metro.ExoticStamp.modules.auth.application.command.ResendOtpCommand;
import metro.ExoticStamp.modules.auth.application.command.ResetPasswordCommand;
import metro.ExoticStamp.modules.auth.application.command.RegisterCommand;
import metro.ExoticStamp.modules.auth.application.command.ResendVerificationCommand;
import metro.ExoticStamp.modules.auth.application.command.VerifyTokenCommand;
import metro.ExoticStamp.modules.auth.application.mapper.AuthAppMapper;
import metro.ExoticStamp.common.response.ApiResponse;
import metro.ExoticStamp.modules.auth.domain.exception.InvalidTokenException;
import metro.ExoticStamp.modules.auth.presentation.dto.request.ForgotPasswordRequest;
import metro.ExoticStamp.modules.auth.presentation.dto.request.LoginRequest;
import metro.ExoticStamp.modules.auth.presentation.dto.request.RegisterRequest;
import metro.ExoticStamp.modules.auth.presentation.dto.request.ResetPasswordRequest;
import metro.ExoticStamp.modules.auth.presentation.dto.request.ResendOtpRequest;
import metro.ExoticStamp.modules.auth.presentation.dto.request.ResendVerificationRequest;
import metro.ExoticStamp.modules.auth.presentation.dto.request.VerifyTokenRequest;
import metro.ExoticStamp.modules.auth.presentation.dto.response.AuthResponse;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Objects;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/auth")
@RequiredArgsConstructor
public class AuthController {

    private static final String REFRESH_TOKEN_COOKIE_NAME = "refresh_token";
    private static final String REFRESH_TOKEN_COOKIE_PATH = "/api/v1/auth/refresh";
    private static final int REFRESH_TOKEN_COOKIE_MAX_AGE_SECONDS = 7 * 24 * 60 * 60;

    private static final int CLEAR_COOKIE_MAX_AGE_SECONDS = 0;

    private final AuthCommandService commandService;

    @PostMapping("/login")
    public ResponseEntity<AuthResponse> login(
            @Valid @RequestBody LoginRequest req,
            HttpServletRequest request,
            HttpServletResponse response
    ) {
        String userAgent = request.getHeader("User-Agent");
        String ip = request.getRemoteAddr();

        LoginCommand cmd = AuthAppMapper.toLoginCommand(req, ip, userAgent);
        AuthResponse res = commandService.login(cmd);

        setRefreshTokenCookie(
                response,
                res.getRefreshToken(),
                request.isSecure()
        );
        res.clearRefreshToken();
        return ResponseEntity.ok(res);
    }

    @PostMapping("/register")
    public ResponseEntity<String> register(
            @Valid @RequestBody RegisterRequest req
    ) {
        RegisterCommand cmd = AuthAppMapper.toRegisterCommand(req);
        commandService.register(cmd);
        return ResponseEntity.ok("Registered successfully! Please check your email for verification.");
    }

    @PostMapping("/verify-email")
    public ResponseEntity<ApiResponse<Void>> verifyEmail(@Valid @RequestBody VerifyTokenRequest req) {
        commandService.verifyEmail(new VerifyTokenCommand(req.getToken()));
        return ResponseEntity.ok(ApiResponse.ok("Email verified successfully.", null));
    }

    @PostMapping("/resend-verification")
    public ResponseEntity<ApiResponse<Void>> resendVerification(
            @Valid @RequestBody ResendVerificationRequest req) {
        commandService.resendVerification(new ResendVerificationCommand(req.getEmail()));
        return ResponseEntity.ok(
                ApiResponse.ok("Verification email sent. Please check your inbox.", null));
    }

    @PostMapping("/forgot-password")
    public ResponseEntity<Void> forgotPassword(@Valid @RequestBody ForgotPasswordRequest req) {
        ForgotPasswordCommand cmd = AuthAppMapper.toForgotPasswordCommand(req);
        commandService.forgotPassword(cmd);
        return ResponseEntity.ok().build();
    }

    @PostMapping("/resend-otp")
    public ResponseEntity<ApiResponse<Void>> resendOtp(
            @Valid @RequestBody ResendOtpRequest req
    ) {
        commandService.resendForgotPasswordOtp(new ResendOtpCommand(req.getEmail()));
        return ResponseEntity.ok(
                ApiResponse.ok("If the email exists, a new OTP has been sent.", null));
    }

    @PostMapping("/reset-password")
    public ResponseEntity<Void> resetPassword(@Valid @RequestBody ResetPasswordRequest req) {
        ResetPasswordCommand cmd = AuthAppMapper.toResetPasswordCommand(req);
        commandService.resetPassword(cmd);
        return ResponseEntity.ok().build();
    }

    @PostMapping("/refresh")
    public ResponseEntity<AuthResponse> refresh(
            HttpServletRequest request,
            HttpServletResponse response
    ) {
        String refreshToken = readCookieValue(request, REFRESH_TOKEN_COOKIE_NAME)
                .orElse(null);
        if (refreshToken == null) {
            throw new InvalidTokenException("Refresh token missing");
        }

        AuthResponse res = commandService.refresh(
                new RefreshTokenCommand(refreshToken)
        );

        setRefreshTokenCookie(
                response,
                res.getRefreshToken(),
                request.isSecure()
        );
        res.clearRefreshToken();
        return ResponseEntity.ok(res);
    }

    @PostMapping("/logout")
    public ResponseEntity<Void> logout(
            @AuthenticationPrincipal UserDetails principal,
            HttpServletRequest request,
            HttpServletResponse response
    ) {
        UUID userId = extractUserId(principal);

        String refreshToken = readCookieValue(request, REFRESH_TOKEN_COOKIE_NAME)
                .orElse(null);
        if (refreshToken != null) {
            commandService.logout(userId, refreshToken);
        }

        clearRefreshTokenCookie(response);
        return ResponseEntity.ok().build();
    }

    @PostMapping("/logout-all")
    public ResponseEntity<Void> logoutAll(
            @AuthenticationPrincipal UserDetails principal,
            HttpServletResponse response
    ) {
        UUID userId = extractUserId(principal);
        commandService.logoutAll(userId);
        clearRefreshTokenCookie(response);
        return ResponseEntity.ok().build();
    }

    private void setRefreshTokenCookie(
            HttpServletResponse response,
            String refreshToken,
            boolean secure
    ) {
        Cookie cookie = new Cookie(REFRESH_TOKEN_COOKIE_NAME, refreshToken);
        cookie.setHttpOnly(true);
        cookie.setSecure(secure);
        cookie.setPath(REFRESH_TOKEN_COOKIE_PATH);
        cookie.setMaxAge(REFRESH_TOKEN_COOKIE_MAX_AGE_SECONDS);
        response.addCookie(cookie);
    }

    private void clearRefreshTokenCookie(HttpServletResponse response) {
        Cookie cookie = new Cookie(REFRESH_TOKEN_COOKIE_NAME, "");
        cookie.setHttpOnly(true);
        cookie.setSecure(false);
        cookie.setPath(REFRESH_TOKEN_COOKIE_PATH);
        cookie.setMaxAge(CLEAR_COOKIE_MAX_AGE_SECONDS);
        response.addCookie(cookie);
    }

    private java.util.Optional<String> readCookieValue(
            HttpServletRequest request,
            String cookieName
    ) {
        Cookie[] cookies = request.getCookies();
        if (cookies == null) {
            return java.util.Optional.empty();
        }
        for (Cookie cookie : cookies) {
            if (Objects.equals(cookie.getName(), cookieName)) {
                return java.util.Optional.ofNullable(cookie.getValue());
            }
        }
        return java.util.Optional.empty();
    }

    private UUID extractUserId(UserDetails principal) {
        if (principal == null) {
            throw new IllegalStateException("Missing principal");
        }
        if (principal instanceof metro.ExoticStamp.modules.user.domain.model.User u) {
            return u.getId();
        }
        throw new IllegalStateException("Unsupported principal type: " + principal.getClass().getName());
    }
}

