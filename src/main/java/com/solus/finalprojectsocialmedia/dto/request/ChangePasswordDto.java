package com.solus.finalprojectsocialmedia.dto.request;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class ChangePasswordDto {
    @NotBlank
    private String password;
    @NotBlank
    private String rePassword;
    @NotBlank
    private String oldPassword;


}
