package com.solus.finalprojectsocialmedia.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.time.Instant;

@Data
public class MessageCreateDto {
    public MessageCreateDto () {

    }


    public MessageCreateDto(String text, Long targetId, Long senderId, Instant createAt) {
        this.text = text;
        this.targetId = targetId;
        this.senderId = senderId;
        this.createAt = createAt;
    }
    @NotBlank(message = "text bos ola bilmez")
    private String text;
    @NotNull(message = "targetId bos ola bilmez")
    private Long targetId;
    @NotNull(message = "senderId bos ola bilmez")
    private Long senderId;
    private Instant createAt;


}
