package com.solus.finalprojectsocialmedia.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import lombok.Data;

@Data
public class BookmarkDto {
    @NotBlank(message = "postId bos ola bilmez")
    private String postId;
}
