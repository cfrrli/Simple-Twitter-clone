package com.solus.finalprojectsocialmedia.controller;

import com.solus.finalprojectsocialmedia.auth.MyUserDetails;
import com.solus.finalprojectsocialmedia.dto.response.TextDto;
import com.solus.finalprojectsocialmedia.dto.request.TranslateDto;
import com.solus.finalprojectsocialmedia.service.LanguageService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RequiredArgsConstructor
@Validated
@RestController
@RequestMapping("/language")
public class LanguageController {
    private final LanguageService languageService;


    @PostMapping("/translate")
    public TextDto translateText(@AuthenticationPrincipal MyUserDetails myUserDetails,
                               @Valid @RequestBody TranslateDto translateDto) {

        return languageService.translateText(myUserDetails.getUser().getLanguage(), translateDto);

    }


}
