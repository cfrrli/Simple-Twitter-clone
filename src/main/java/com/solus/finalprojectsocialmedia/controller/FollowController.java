package com.solus.finalprojectsocialmedia.controller;

import com.solus.finalprojectsocialmedia.auth.MyUserDetails;
import com.solus.finalprojectsocialmedia.dto.response.UserBasicDto;
import com.solus.finalprojectsocialmedia.service.FollowService;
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
@RequestMapping("/follow")
public class FollowController {
    private final FollowService followService;


    @GetMapping("/follower/{userId}")
    @ResponseStatus(HttpStatus.OK)
    public Page<UserBasicDto> findFollowers(@PathVariable @NotNull @Positive Long userId,
                                            @RequestParam(defaultValue = "0") @PositiveOrZero int page,
                                            @RequestParam(defaultValue = "10") @Positive int size) {
        return followService.findFollowers(userId, page, size);

    }

    @GetMapping("/following/{userId}")
    @ResponseStatus(HttpStatus.OK)
    public Page<UserBasicDto> findFollowings(@PathVariable @NotNull @Positive Long userId,
                                             @RequestParam(defaultValue = "0") @PositiveOrZero int page,
                                             @RequestParam(defaultValue = "10") @Positive int size) {
        return followService.findFollowings(userId, page, size);

    }

    @GetMapping("/check/{target-id}")
    @ResponseStatus(HttpStatus.OK)
    public boolean checkFollow(@AuthenticationPrincipal MyUserDetails myUserDetails,
                               @PathVariable(name = "target-id") @NotNull @Positive Long targetId) {
        return followService.checkFollow(myUserDetails.getUserId(), targetId);
    }

    @PostMapping("/{target-id}/follow")
    @ResponseStatus(HttpStatus.CREATED)
    public void followUserById(@AuthenticationPrincipal MyUserDetails myUserDetails,
                               @PathVariable(name = "target-id") @NotNull @Positive Long targetId) {
        followService.followUserById(myUserDetails.getUserId(), targetId);
    }

    @DeleteMapping("/{target-id}/unfollow")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void unfollowUserById(@AuthenticationPrincipal MyUserDetails myUserDetails,
                                 @PathVariable(name = "target-id") @NotNull @Positive Long targetId) {
        followService.unfollowUserById(myUserDetails.getUserId(), targetId);
    }


}
