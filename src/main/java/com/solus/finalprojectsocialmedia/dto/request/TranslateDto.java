package com.solus.finalprojectsocialmedia.dto.request;

import com.github.pemistahl.lingua.api.IsoCode639_1;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class TranslateDto {
    @NotBlank(message = "text bos ola bilmez")
    private String text;
    @NotNull(message = "source bos ola bilmez")
    private IsoCode639_1 source;

}
