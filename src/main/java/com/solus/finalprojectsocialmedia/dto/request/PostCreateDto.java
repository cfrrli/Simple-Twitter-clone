package com.solus.finalprojectsocialmedia.dto.request;


import com.solus.finalprojectsocialmedia.enums.PostType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class PostCreateDto {
    @NotBlank
    private String text;
    @NotNull
    private PostType postType;
    private String mainPostId;
    private String pathKey;
    private String repostPostId;
}
