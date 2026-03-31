package com.solus.finalprojectsocialmedia.controller;

import com.solus.finalprojectsocialmedia.auth.MyUserDetails;
import com.solus.finalprojectsocialmedia.dto.response.NotificationDto;
import com.solus.finalprojectsocialmedia.service.NotificationService;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.PositiveOrZero;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RequiredArgsConstructor
@Validated
@RestController
@RequestMapping("/notification")
public class NotificationController {
    private final NotificationService notificationService;

    @GetMapping
    public Page<NotificationDto> getUserNotifications(@AuthenticationPrincipal MyUserDetails myUserDetails,
                                                  @RequestParam(defaultValue = "0") @PositiveOrZero int page,
                                                      @RequestParam(defaultValue = "10") @Positive int size ){
        return notificationService.getUserNotifications(myUserDetails.getUserId(), page, size);
    }






}
