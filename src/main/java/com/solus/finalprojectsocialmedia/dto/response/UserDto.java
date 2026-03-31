package com.solus.finalprojectsocialmedia.dto.response;

import lombok.Data;

import java.time.Instant;
import java.time.LocalDate;

@Data
public class UserDto {
    private Long id;
    private String userName;
    private String name;
    private String biography;
    private String profilePic;
    private LocalDate birthDate;
    private Instant createOn;
}
