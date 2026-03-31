package com.solus.finalprojectsocialmedia.controller;


import com.solus.finalprojectsocialmedia.auth.MyUserDetails;
import com.solus.finalprojectsocialmedia.dto.request.*;
import com.solus.finalprojectsocialmedia.service.AuthService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RequiredArgsConstructor
@RestController
@RequestMapping("/auth")
public class AuthController {
    private final AuthService authService;

    @PostMapping("/login")
    @ResponseStatus(HttpStatus.OK)
    public TokenPairDto login(@Valid @RequestBody LoginDto loginDto) {
        return authService.login(loginDto);
    }

    @DeleteMapping("/logout")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void logout() {
        authService.logout();
    }

    @PostMapping("/register")
    @ResponseStatus(HttpStatus.CREATED)
    public void register(@Valid @RequestBody RegisterDto registerDto) {
        authService.register(registerDto);
    }

    @PostMapping("/refresh-token")
    @ResponseStatus(HttpStatus.OK)
    public TokenPairDto getRefreshToken(@Valid @RequestBody TokenPairDto tokenPairDto) {
        return authService.getRefreshToken(tokenPairDto);
    }

    @PatchMapping("/reset-password")
    @ResponseStatus(HttpStatus.OK)
    public void changePassword(@AuthenticationPrincipal MyUserDetails myUserDetails,
                               @Valid @RequestBody ChangePasswordDto passwordDto) {
        authService.changePassword(myUserDetails.getUserId(), passwordDto);
    }

    @PatchMapping("/reset-email")
    @ResponseStatus(HttpStatus.OK)
    public void changeEmail(@AuthenticationPrincipal MyUserDetails myUserDetails,
                            @Valid @RequestBody ChangeEmailRequest changeEmailRequest) {
        authService.changeEmail(myUserDetails.getUserId(), changeEmailRequest);

    }


    @PatchMapping("/update-username")
    @ResponseStatus(HttpStatus.OK)
    public TokenPairDto changeUsername(@AuthenticationPrincipal MyUserDetails myUserDetails,
                               @Valid @RequestBody ChangeUsernameDto changeUsernameDto) {
      return   authService.changeUsername(myUserDetails.getUserId(), changeUsernameDto);
    }

    @DeleteMapping("/delete")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteUser(@AuthenticationPrincipal MyUserDetails myUserDetails,
                           @Valid @RequestBody PasswordDto passwordDto) {
        authService.deleteUser(myUserDetails.getUserId(), passwordDto);
    }


}
