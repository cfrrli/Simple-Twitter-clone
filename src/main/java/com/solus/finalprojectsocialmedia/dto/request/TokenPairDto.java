package com.solus.finalprojectsocialmedia.dto.request;

import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class TokenPairDto {
    @NotBlank(message = "jwtToken bos ola bilmez")
    private String jwtToken;
    @NotBlank(message = "refreshToken bos ola bilmez")
    private String refreshToken;
}
