package com.solus.finalprojectsocialmedia.mapper;

import com.solus.finalprojectsocialmedia.dto.response.UserBasicDto;
import com.solus.finalprojectsocialmedia.dto.response.UserDto;
import com.solus.finalprojectsocialmedia.model.User;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface UserMapper {

    UserDto userToUserDto (User user);
    UserBasicDto userToBasicDto (User user);


}
