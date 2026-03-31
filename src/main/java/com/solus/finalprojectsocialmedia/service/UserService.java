package com.solus.finalprojectsocialmedia.service;

import com.solus.finalprojectsocialmedia.dto.request.UserUpdateDto;
import com.solus.finalprojectsocialmedia.dto.response.UserDto;
import com.solus.finalprojectsocialmedia.exception.FileTypeException;
import com.solus.finalprojectsocialmedia.exception.NotFoundException;
import com.solus.finalprojectsocialmedia.exception.SelfServiceException;
import com.solus.finalprojectsocialmedia.mapper.UserMapper;
import com.solus.finalprojectsocialmedia.model.User;
import com.solus.finalprojectsocialmedia.repository.UserRepository;
import com.solus.finalprojectsocialmedia.util.CustomMongoTemplate;
import com.solus.finalprojectsocialmedia.util.ImageService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

@Slf4j
@RequiredArgsConstructor
@Service
public class UserService {
    @Value("${app.upload.dir}")
    private String userImageDir;
    private final UserMapper userMapper;
    private final UserRepository userRepository;
    private final ImageService imageService;
    private final CustomMongoTemplate mongoTemplate;

    public Page<UserDto> findAll(int page, int size) {
        log.debug("findAll method started. Page:{}, Size: {}", page, size);
        Pageable pageable = PageRequest.of(page, size);
        Page<User> userPage = userRepository.findAll(pageable);
        if (userPage.isEmpty()) {
            log.debug("Empty page sent");
            return Page.empty();
        }
        Page<UserDto> dtoPage = userPage.map(userMapper::userToUserDto);
        log.debug("Users were sent");
        return dtoPage;
    }

    public UserDto findById(Long userId) {
        log.debug("findById method started. User id: {}", userId);
        User user = userRepository.findById(userId).orElseThrow(() -> new NotFoundException("user not found"));
        UserDto userDto = userMapper.userToUserDto(user);
        log.debug("User finded: User id: {}", userDto);
        return userDto;
    }

    public void updateUser(UserUpdateDto updateDto, Long userId) {
        log.debug("updateUser started. User id: {}", userId);
        User user = userRepository.findById(userId).orElseThrow(() -> new NotFoundException("user not found"));
        user.setName(updateDto.getName());
        mongoTemplate.updateName(user.getId(), user.getName());
        user.setBiography(updateDto.getBiography());
        userRepository.save(user);
        log.debug("User updated successfully. User id: {}", userId);
    }

    public void updateProfilePic(Long userId, MultipartFile image) {
        log.debug("updateProfilePic started.  User id: {}", userId);
        if (!image.getContentType().startsWith("image/")) throw new FileTypeException("yalnizca image olar");
        User user = userRepository.findById(userId).orElseThrow(() -> new NotFoundException("User tapilmadi"));
        String media = imageService.addMedia(image, userImageDir);
        user.setProfilePic(media);
        userRepository.save(user);
        mongoTemplate.updateProfilePic(user.getId(), media);
        log.debug("Profile picture updated.  User id: {}", userId);
    }


    public UserDto findByUsername(String username) {
        log.debug("findByUsername started. username: {}", username);
        User user = userRepository.findByUsername(username.toLowerCase()).orElseThrow(() -> new NotFoundException("User tapilmadi"));
        UserDto userDto = userMapper.userToUserDto(user);
        log.debug("User found by username: {}", username);

        return userDto;
    }

    public void deletProfilePic(Long userId) {
        log.info("deleteProfilePic started. User id: {}", userId);
        User user = userRepository.findById(userId).orElseThrow(() -> new NotFoundException("User tapilmadi"));
        imageService.deleteImage(userImageDir, user.getProfilePic());
        user.setProfilePic(null);
        userRepository.save(user);
        mongoTemplate.updateProfilePic(userId, null);
        log.info("Profile picture deleted. User id: {}", userId);
    }

    public void deleteUserByAdmin(Long target, Long userId) {
        log.info("Admin delete user request. adminId: {}, targetUserId: {}", userId, target);
        if (target.equals(userId)) throw new SelfServiceException("oz profilini burdan sile bilmersen");
        if (!userRepository.existsById(target)) {
            log.warn("Admin tried to delete non existing user. targetUserId: {}", target);
            throw new NotFoundException("user tapilmadi");
        }
        userRepository.deleteById(target);
        log.info("User deleted by admin. adminId: {}, targetUserId: {}", userId, target);
    }
}
