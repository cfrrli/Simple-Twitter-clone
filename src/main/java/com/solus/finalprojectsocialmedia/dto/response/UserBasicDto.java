package com.solus.finalprojectsocialmedia.dto.response;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
public class UserBasicDto {

    public UserBasicDto (Long id,String name , String username, String profilePic) {
        this.id = id;
        this.name = name;
        this.username = username;
        this.profilePic = profilePic;
    }
    private Long id;
    private String username;
    private String profilePic;
    private String name;
}
