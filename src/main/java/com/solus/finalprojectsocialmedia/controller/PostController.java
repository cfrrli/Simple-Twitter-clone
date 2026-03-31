package com.solus.finalprojectsocialmedia.controller;

import com.solus.finalprojectsocialmedia.auth.MyUserDetails;
import com.solus.finalprojectsocialmedia.dto.response.MediaPathDto;
import com.solus.finalprojectsocialmedia.dto.request.PostCreateDto;
import com.solus.finalprojectsocialmedia.dto.response.PostDto;
import com.solus.finalprojectsocialmedia.service.PostService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@RequiredArgsConstructor
@Validated
@RestController
@RequestMapping("/post")
public class PostController {
    private final PostService postService;

    @GetMapping("/my-posts")
    @ResponseStatus(HttpStatus.OK)
    public Page<PostDto> getMyPosts(@AuthenticationPrincipal MyUserDetails myUserDetails,
                                    @RequestParam(defaultValue = "0") @PositiveOrZero int page,
                                    @RequestParam(defaultValue = "10") @Positive int size) {
       return postService.getMyPosts(myUserDetails.getUserId(), page, size);
    }

    @GetMapping("/{post-id}")
    @ResponseStatus(HttpStatus.OK)
    public PostDto findById(@PathVariable(name = "post-id") @NotBlank String postId) {
        return postService.findById(postId);
    }

    @GetMapping("/user")
    @ResponseStatus(HttpStatus.OK)
    public Page<PostDto> findUserPosts(@RequestParam(name = "user-id") @NotNull @Positive Long userId,
                                       @RequestParam(defaultValue = "0") @PositiveOrZero int page,
                                       @RequestParam(defaultValue = "10") @Positive int size) {
        return postService.findUserPosts(userId, page, size);
    }

    @GetMapping("/repost/{post-id}")
    @ResponseStatus(HttpStatus.OK)
    public Page<PostDto> findPostReposts (@PathVariable(name = "post-id") @NotBlank String  postId,
                                          @RequestParam(defaultValue = "0") @PositiveOrZero int page,
                                          @RequestParam(defaultValue = "10") @Positive int size){
        return postService.findPostReposts(postId, page, size);
    }

    @GetMapping("/comment/{post-id}")
    @ResponseStatus(HttpStatus.OK)
    public Page<PostDto> findPostComments (@PathVariable(name = "post-id") @NotBlank String  postId,
                                           @RequestParam(defaultValue = "0") @PositiveOrZero int page,
                                           @RequestParam(defaultValue = "10") @Positive int size){
        return postService.findPostComments(postId, page, size);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.OK)
    public void createPost(@AuthenticationPrincipal MyUserDetails myUserDetails,
                      @Valid @RequestBody PostCreateDto createDto) {
        postService.createPost(myUserDetails.getUserId(), createDto);
    }

    @PostMapping( value = "/media", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public MediaPathDto uploadMedia(@RequestPart List<MultipartFile> mediaList) {
        return postService.uploadMedia( mediaList);

    }

    @DeleteMapping("/delete/{postId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deletePost(@AuthenticationPrincipal MyUserDetails myUserDetails,
                           @PathVariable @NotBlank String postId) {
        postService.deletePost(myUserDetails.getUserId(), postId);
    }


}
