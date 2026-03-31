package com.solus.finalprojectsocialmedia.dto.request;

import com.solus.finalprojectsocialmedia.enums.OtpCodeType;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class MailOtpDto {
    @NotBlank
    @Email(message = "email olmalidir")
    private String email;
    @NotBlank
    private String otpCode;
    @NotNull
    private OtpCodeType otpCodeType;

}
