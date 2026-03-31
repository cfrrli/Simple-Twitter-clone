package com.solus.finalprojectsocialmedia.dto.request;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class ChangeEmailRequest {
    @NotBlank
    private String password;
    @NotBlank
    private String email;
}
