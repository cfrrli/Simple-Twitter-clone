package com.solus.finalprojectsocialmedia.dto.request;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class ChangeUsernameDto {
    @NotBlank
    private String newUsername;
    @NotBlank
    private String password;


}
