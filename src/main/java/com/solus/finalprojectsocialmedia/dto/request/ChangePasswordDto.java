package com.solus.finalprojectsocialmedia.dto.request;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class ChangePasswordDto {
    @NotBlank(message = "password bos ola bilmez")
    private String password;
    @NotBlank(message = "rePassword bos ola bilmez")
    private String rePassword;
    @NotBlank(message = "oldPassword bos ola bilmez")
    private String oldPassword;


}
