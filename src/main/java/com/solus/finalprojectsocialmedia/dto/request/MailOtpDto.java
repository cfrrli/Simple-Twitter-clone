package com.solus.finalprojectsocialmedia.dto.request;

import com.solus.finalprojectsocialmedia.enums.OtpCodeType;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class MailOtpDto {
    @NotBlank(message = "email bos ola bilmez")
    @Email(message = "email olmalidir")
    private String email;
    @NotBlank(message = "otpCode bos ola bilmez")
    private String otpCode;
    @NotNull(message = "otpCodeType bos ola bilmez")
    private OtpCodeType otpCodeType;

}
