package com.solus.finalprojectsocialmedia.controller;

import com.solus.finalprojectsocialmedia.auth.MyUserDetails;
import com.solus.finalprojectsocialmedia.dto.response.PostDto;
import com.solus.finalprojectsocialmedia.dto.response.UserDto;
import com.solus.finalprojectsocialmedia.service.AuthService;
import com.solus.finalprojectsocialmedia.service.PostService;
import com.solus.finalprojectsocialmedia.service.UserService;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.PositiveOrZero;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

@RequiredArgsConstructor
@Validated
@RestController
@RequestMapping("/admin")
public class AdminController {
    private final UserService userService;
    private final PostService postService;
    private final AuthService authService;

    @GetMapping("/post")
    @ResponseStatus(HttpStatus.OK)
    public Page<PostDto> findAllPost(@RequestParam(defaultValue = "0") @PositiveOrZero int page,
                                     @RequestParam(defaultValue = "10") @Positive int size) {
        return postService.findAll(page, size);

    }

    @GetMapping("/user")
    @ResponseStatus(HttpStatus.OK)
    public Page<UserDto> findAllUsers(@RequestParam(defaultValue = "0") @PositiveOrZero int page,
                                      @RequestParam(defaultValue = "10") @Positive int size) {
        return userService.findAll(page, size);
    }


    @GetMapping("/make-admin/{user-id}")
    @ResponseStatus(HttpStatus.OK)
    public void makeAdmin(@PathVariable(name = "user-id") @NotNull Long userId) {
        authService.makeAdmin(userId);
    }

    @DeleteMapping("/delete-user/{user-id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteUserByAdmin(@AuthenticationPrincipal MyUserDetails myUserDetails,
                                  @PathVariable(name = "user-id") @NotNull Long userId) {
        userService.deleteUserByAdmin(myUserDetails.getUserId(), userId);
    }

    @DeleteMapping("/delete-post/{post-id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deletePostByAdmin(@AuthenticationPrincipal MyUserDetails myUserDetails,
                                  @PathVariable(name = "post-id") @NotBlank String postId) {
        postService.deletePostByAdmin(myUserDetails.getUserId(), postId);
    }

}
