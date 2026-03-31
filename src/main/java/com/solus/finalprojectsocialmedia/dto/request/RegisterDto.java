package com.solus.finalprojectsocialmedia.dto.request;

import com.github.pemistahl.lingua.api.IsoCode639_1;
import jakarta.validation.constraints.*;
import lombok.Data;

import java.time.LocalDate;

@Data
public class RegisterDto {
    @NotBlank(message = "username bos ola bilmez")
    private String username;

    @NotBlank(message = "password bos ola bilmez")
    @Size(min = 8, message = "password minimum 8 simvoldan ibaret olmalidir")
    private String password;

    @Email(message = "email formati duzgun deyil")
    private String email;

    @Past(message = "dogum tarixi duzgun deyil")
    private LocalDate birthDate;

    @NotNull(message = "dil secimi etmelisen")
    private IsoCode639_1 language ;


}
