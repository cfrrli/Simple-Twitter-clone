package com.solus.finalprojectsocialmedia.service;

import com.solus.finalprojectsocialmedia.dto.request.UserUpdateDto;
import com.solus.finalprojectsocialmedia.dto.response.UserDto;
import com.solus.finalprojectsocialmedia.exception.FileTypeException;
import com.solus.finalprojectsocialmedia.exception.NotFoundException;
import com.solus.finalprojectsocialmedia.mapper.UserMapper;
import com.solus.finalprojectsocialmedia.model.User;
import com.solus.finalprojectsocialmedia.repository.UserRepository;
import com.solus.finalprojectsocialmedia.util.CustomMongoTemplate;
import com.solus.finalprojectsocialmedia.util.ImageService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(org.mockito.junit.jupiter.MockitoExtension.class)
class UserServiceTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private ImageService imageService;

    @Mock
    private CustomMongoTemplate mongoTemplate;

    @Mock
    private UserMapper userMapper;

    @InjectMocks
    private UserService userService;


    @BeforeEach
    void setup() {
        ReflectionTestUtils.setField(userService, "userImageDir", "path");
    }
    @Test
    void findAll_success() {
        Pageable pageable = PageRequest.of(0,10);
        User user1 = new User(); user1.setId(1L);
        User user2 = new User(); user2.setId(2L);
        Page<User> userPage = new PageImpl<>(List.of(user1,user2));
        when(userRepository.findAll(pageable)).thenReturn(userPage);

        UserDto dto1 = new UserDto(); dto1.setId(1L);
        UserDto dto2 = new UserDto(); dto2.setId(2L);
        when(userMapper.userToUserDto(user1)).thenReturn(dto1);
        when(userMapper.userToUserDto(user2)).thenReturn(dto2);

        Page<UserDto> result = userService.findAll(0,10);
        assertEquals(2,result.getContent().size());
        assertEquals(1L,result.getContent().get(0).getId());
        assertEquals(2L,result.getContent().get(1).getId());
    }

    @Test
    void findindById_userNotFound_throwException() {
        when(userRepository.findById(1L)).thenReturn(Optional.empty());
        assertThrows(NotFoundException.class, () -> userService.findById(1L));
    }

    @Test
    void findindById_success() {
        User user = new User(); user.setId(1L);
        when(userRepository.findById(1L)).thenReturn(Optional.of(user));
        UserDto dto = new UserDto(); dto.setId(1L);
        when(userMapper.userToUserDto(user)).thenReturn(dto);

        UserDto result = userService.findById(1L);
        assertEquals(1L, result.getId());
    }

    @Test
    void updateUser_userNotFound_throwException() {
        UserUpdateDto updateDto = new UserUpdateDto();
        when(userRepository.findById(1L)).thenReturn(Optional.empty());
        assertThrows(NotFoundException.class, () -> userService.updateUser(updateDto, 1L));
    }

    @Test
    void updateUser_success() {
        UserUpdateDto updateDto = new UserUpdateDto();
        updateDto.setName("New Name");
        updateDto.setBiography("Bio");
        User user = new User(); user.setId(1L);
        when(userRepository.findById(1L)).thenReturn(Optional.of(user));

        userService.updateUser(updateDto, 1L);

        assertEquals("New Name", user.getName());
        assertEquals("Bio", user.getBiography());
        verify(mongoTemplate).updateName(1L, "New Name");
        verify(userRepository).save(user);
    }

    @Test
    void updateProfilePic_userNotFound_throwException() {
        MultipartFile file = mock(MultipartFile.class);
        when(file.getContentType()).thenReturn("image/png");
        when(userRepository.findById(1L)).thenReturn(Optional.empty());
        assertThrows(NotFoundException.class, () -> userService.updateProfilePic(1L, file));
    }

    @Test
    void updateProfilePic_notImage_throwException() {
        MultipartFile file = mock(MultipartFile.class);
        when(file.getContentType()).thenReturn("application/pdf");
        assertThrows(FileTypeException.class, () -> userService.updateProfilePic(1L, file));
    }

    @Test
    void updateProfilePic_success() {
        MultipartFile file = mock(MultipartFile.class);
        when(file.getContentType()).thenReturn("image/png");
        User user = new User(); user.setId(1L);
        when(userRepository.findById(1L)).thenReturn(Optional.of(user));
        when(imageService.addMedia(file, "path")).thenReturn("pic.png");

        userService.updateProfilePic(1L, file);

        assertEquals("pic.png", user.getProfilePic());
        verify(userRepository).save(user);
        verify(mongoTemplate).updateProfilePic(1L,"pic.png");
    }

    @Test
    void findByUsername_userNotFound_throwException() {
        when(userRepository.findByUsername("user1")).thenReturn(Optional.empty());
        assertThrows(NotFoundException.class, () -> userService.findByUsername("user1"));
    }

    @Test
    void findByUsername_success() {
        User user = new User(); user.setId(1L);
        when(userRepository.findByUsername("user1")).thenReturn(Optional.of(user));
        UserDto dto = new UserDto(); dto.setId(1L);
        when(userMapper.userToUserDto(user)).thenReturn(dto);

        UserDto result = userService.findByUsername("user1");
        assertEquals(1L, result.getId());
    }

    @Test
    void deletProfilePic_userNotFound_throwException() {
        when(userRepository.findById(1L)).thenReturn(Optional.empty());
        assertThrows(NotFoundException.class, () -> userService.deletProfilePic(1L));
    }

    @Test
    void deletProfilePic_success() {
        User user = new User(); user.setId(1L); user.setProfilePic("pic.png");
        when(userRepository.findById(1L)).thenReturn(Optional.of(user));

        userService.deletProfilePic(1L);

        assertNull(user.getProfilePic());
        verify(imageService).deleteImage("path","pic.png");
        verify(userRepository).save(user);
        verify(mongoTemplate).updateProfilePic(1L,null);
    }
}