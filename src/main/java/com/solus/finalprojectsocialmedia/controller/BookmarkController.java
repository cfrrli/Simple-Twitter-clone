package com.solus.finalprojectsocialmedia.controller;

import com.solus.finalprojectsocialmedia.auth.MyUserDetails;
import com.solus.finalprojectsocialmedia.dto.request.BookmarkDto;
import com.solus.finalprojectsocialmedia.dto.response.PostDto;
import com.solus.finalprojectsocialmedia.service.BookmarkService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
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
@RequestMapping("/bookmark")
public class BookmarkController {
    private final BookmarkService bookmarkService;

    @GetMapping
    @ResponseStatus(HttpStatus.OK)
    public Page<PostDto> findBokmarks (@AuthenticationPrincipal MyUserDetails myUserDetails,
                                 @RequestParam(defaultValue = "0") @PositiveOrZero int page,
                                     @RequestParam(defaultValue = "10")  @Positive int size) {
        return bookmarkService.findBookmarks(myUserDetails.getUserId(), page, size);
    }

    @GetMapping("/check/{post-id}")
    @ResponseStatus(HttpStatus.OK)
    public boolean checkBookmark(@AuthenticationPrincipal MyUserDetails myUserDetails,
                               @PathVariable(name = "post-id") @NotBlank  String postId) {
        return bookmarkService.checkBookmark(myUserDetails.getUserId(), postId);

    }


    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public void createBookmark(@AuthenticationPrincipal MyUserDetails myUserDetails,
                            @RequestBody   @Valid BookmarkDto bookmarkDto) {
        bookmarkService.createBookmark(myUserDetails.getUserId(), bookmarkDto);
    }

    @DeleteMapping("/{post-id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteBookmark (@AuthenticationPrincipal MyUserDetails myUserDetails,
                             @PathVariable(name = "post-id") @NotBlank   String postId){
        bookmarkService.deleteBookmark(myUserDetails.getUserId(), postId);
    }







}
