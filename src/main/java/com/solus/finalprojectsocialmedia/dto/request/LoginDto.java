package com.solus.finalprojectsocialmedia.dto.request;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class LoginDto {
    @NotBlank(message = "username bos ola bilmez")
    private String username;
    @NotBlank(message = "password bos ola bilmez")
    private String password;

}
