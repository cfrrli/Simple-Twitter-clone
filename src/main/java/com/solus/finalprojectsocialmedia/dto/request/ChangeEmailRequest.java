package com.solus.finalprojectsocialmedia.dto.request;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class ChangeEmailRequest {
    @NotBlank(message = "password bos ola bilmez")
    private String password;
    @NotBlank(message = "email bos ola bilmez")
    private String email;
}
