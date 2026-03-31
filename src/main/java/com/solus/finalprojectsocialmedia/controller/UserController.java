package com.solus.finalprojectsocialmedia.controller;

import com.solus.finalprojectsocialmedia.auth.MyUserDetails;
import com.solus.finalprojectsocialmedia.dto.response.UserDto;
import com.solus.finalprojectsocialmedia.dto.request.UserUpdateDto;
import com.solus.finalprojectsocialmedia.service.UserService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.RequiredArgsConstructor;

import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

@RequiredArgsConstructor
@Validated
@RestController
@RequestMapping("/user")
public class UserController {
    private final UserService userService;

    @GetMapping("/{userId}")
    @ResponseStatus(HttpStatus.OK)
    public UserDto findById(@PathVariable @NotNull @Positive Long userId) {
        return userService.findById(userId);
    }

    @GetMapping("/search")
    @ResponseStatus(HttpStatus.OK)
    public UserDto findByUsername(@RequestParam @NotBlank String username) {
        return userService.findByUsername(username);
    }

    @PatchMapping("/update-user")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void updateUser(@Valid @RequestBody UserUpdateDto updateDto,
                           @AuthenticationPrincipal MyUserDetails myUserDetails) {
        userService.updateUser(updateDto, myUserDetails.getUserId());
    }

    @PatchMapping(value = "/update-image", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void updateProfilePic(@AuthenticationPrincipal MyUserDetails myUserDetails,
                                 @RequestPart(name = "image") @NotNull MultipartFile image) {
        userService.updateProfilePic(myUserDetails.getUserId(), image);
    }

    @DeleteMapping("/delete-profilepic")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteProfilePic (@AuthenticationPrincipal MyUserDetails myUserDetails) {
        userService.deletProfilePic(myUserDetails.getUserId());
    }




}
