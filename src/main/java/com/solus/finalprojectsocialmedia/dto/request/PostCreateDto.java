package com.solus.finalprojectsocialmedia.dto.request;


import com.solus.finalprojectsocialmedia.enums.PostType;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class PostCreateDto {
    @NotBlank(message = "text bos ola bilmez")
    @Size(max = 100, message = "max 100 character olar biler")
    private String text;
    @NotNull(message = "postType bos ola bilmez")
    private PostType postType;
    private String mainPostId;
    private String pathKey;
    private String repostPostId;
}
