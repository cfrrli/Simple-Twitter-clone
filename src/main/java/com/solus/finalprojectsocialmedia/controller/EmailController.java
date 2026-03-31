package com.solus.finalprojectsocialmedia.controller;

import com.solus.finalprojectsocialmedia.dto.request.MailOtpDto;
import com.solus.finalprojectsocialmedia.service.EmailService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RequiredArgsConstructor
@RestController
@RequestMapping("/email")
public class EmailController {
    private final EmailService emailService;

    @PostMapping("/check-otp-register")
    @ResponseStatus(HttpStatus.OK)
    public void checkOtpCode(@Valid @RequestBody MailOtpDto otpDto) {
        emailService.checkOtpCode(otpDto);
    }

    @PostMapping("/check-otp-change-email")
    @ResponseStatus(HttpStatus.OK)
    public void checkOtpForChangeEmail(@Valid @RequestBody MailOtpDto otpDto) {
        emailService.checkOtpCode(otpDto);
    }


}
