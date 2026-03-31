package com.solus.finalprojectsocialmedia.dto.request;

import com.github.pemistahl.lingua.api.IsoCode639_1;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class TranslateDto {
    @NotBlank
    private String text;
    @NotNull
    private IsoCode639_1 source;

}
