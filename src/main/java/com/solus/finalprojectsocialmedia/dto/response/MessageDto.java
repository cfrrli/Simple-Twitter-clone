package com.solus.finalprojectsocialmedia.dto.response;

import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;

@Data
@NoArgsConstructor
@Builder
public class MessageDto {

    public MessageDto(Long id, String text, Long sender, Long target, Instant cretateAt) {
        this.id = id;
        this.text = text;
        this.sender = sender;
        this.target = target;
        this.cretateAt = cretateAt;
    }

    private Long id;
    private String text;
    private Long sender;
    private Long target;
    private Instant cretateAt;


}
