package com.solus.finalprojectsocialmedia.dto.request;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class ChangeUsernameDto {
    @NotBlank(message = "newUsername bos ola bilmez")
    private String newUsername;
    @NotBlank(message = "password bos ola bilmez")
    private String password;


}
