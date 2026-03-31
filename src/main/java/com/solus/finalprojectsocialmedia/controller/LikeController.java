package com.solus.finalprojectsocialmedia.controller;

import com.solus.finalprojectsocialmedia.auth.MyUserDetails;
import com.solus.finalprojectsocialmedia.dto.response.PostDto;
import com.solus.finalprojectsocialmedia.dto.response.UserBasicDto;
import com.solus.finalprojectsocialmedia.service.LikeService;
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
@RequestMapping("/like")
public class LikeController {
    private final LikeService likeService;

    @GetMapping("/{user-id}")
    @ResponseStatus(HttpStatus.OK)
    public Page<PostDto> findPostsLikedByUser(@PathVariable(name = "user-id") @NotNull @Positive Long userId,
                                              @RequestParam(defaultValue = "0") @PositiveOrZero int page,
                                              @RequestParam(defaultValue = "10") @Positive int size) {
        return likeService.findPostsLikedByUser(userId, page, size);
    }

    @GetMapping("/post/{post-id}")
    @ResponseStatus(HttpStatus.OK)
    public Page<UserBasicDto> findUsersWhoLikedPost(@PathVariable(name = "post-id") @NotBlank String postId,
                                                    @RequestParam(defaultValue = "0") @PositiveOrZero int page,
                                                    @RequestParam(defaultValue = "10") @Positive int size) {
        return likeService.findUsersWhoLikedPost(postId, page, size);
    }


    @PostMapping("/{post-id}")
    @ResponseStatus(HttpStatus.CREATED)
    public void likePost(@AuthenticationPrincipal MyUserDetails myUserDetails,
                         @PathVariable(name = "post-id") @NotBlank String postId) {
        likeService.likePost(myUserDetails.getUserId(), postId);

    }

    @DeleteMapping("/{post-id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void unlikePost(@AuthenticationPrincipal MyUserDetails myUserDetails,
                           @PathVariable(name = "post-id") @NotBlank String postId) {
        likeService.unlikePost(myUserDetails.getUserId(), postId);
    }

    @GetMapping("/check/{post-id}")
    @ResponseStatus(HttpStatus.OK)
    public boolean checkLike(@AuthenticationPrincipal MyUserDetails myUserDetails,
                             @PathVariable(name = "post-id") @NotBlank String postId) {
        return likeService.checkLike(myUserDetails.getUserId(), postId);
    }


}
