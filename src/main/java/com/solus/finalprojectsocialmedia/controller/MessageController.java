package com.solus.finalprojectsocialmedia.controller;

import com.solus.finalprojectsocialmedia.auth.MyUserDetails;
import com.solus.finalprojectsocialmedia.dto.response.MessageDto;
import com.solus.finalprojectsocialmedia.dto.response.UserBasicDto;
import com.solus.finalprojectsocialmedia.service.MessageService;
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
@RequestMapping("/message")
public class MessageController {
    private final MessageService messageService;


    @GetMapping("/users")
    @ResponseStatus(HttpStatus.OK)
    public Page<UserBasicDto> getChatList(@AuthenticationPrincipal MyUserDetails myUserDetails,
                                          @RequestParam(defaultValue = "0")  @PositiveOrZero int page,
                                          @RequestParam(defaultValue = "10")  @Positive int size) {
        return messageService.getChatList(myUserDetails.getUserId(), page, size);

    }

    @GetMapping("/chat")
    @ResponseStatus(HttpStatus.OK)
    public Page<MessageDto> getChat(@AuthenticationPrincipal MyUserDetails myUserDetails,
                                    @RequestParam(name = "target-id")  @NotNull @Positive Long targetId,
                                    @RequestParam(defaultValue = "0")  @PositiveOrZero int page,
                                    @RequestParam(defaultValue = "10")  @Positive int size) {
        return messageService.getChat(myUserDetails.getUserId(), targetId, page, size);
    }

    @DeleteMapping("/{messageId}")
    public void deleteMessage(@AuthenticationPrincipal MyUserDetails myUserDetails,
                               @PathVariable @NotNull @Positive Long messageId) {
        messageService.deleteMessage(myUserDetails.getUserId(), messageId);
    }


}
