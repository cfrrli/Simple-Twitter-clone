package com.solus.finalprojectsocialmedia.service;

import com.github.pemistahl.lingua.api.IsoCode639_1;
import com.github.pemistahl.lingua.api.Language;
import com.github.pemistahl.lingua.api.LanguageDetector;
import com.solus.finalprojectsocialmedia.dto.response.TextDto;
import com.solus.finalprojectsocialmedia.dto.request.TranslateDto;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;

import java.util.HashMap;
import java.util.Map;

@RequiredArgsConstructor
@Slf4j
@Service
public class LanguageService {
    private final LanguageDetector languageDetector;
    private final WebClient webClient;


    public IsoCode639_1 detect(String text) {
        log.debug("detect method started");
        Language language = languageDetector.detectLanguageOf(text);
        IsoCode639_1 languageCode = language.getIsoCode639_1();
        log.debug("Text's language has been identified");
        return languageCode;

    }

    public TextDto translateText(IsoCode639_1 target, TranslateDto translateDto) {
        log.info("translateText method started. Source: {}, Target: {}", translateDto.getSource(), target);
        Map<String, Object> template = new HashMap<>();
        template.put("q", translateDto.getText());
        template.put("source", translateDto.getSource().toString().toLowerCase());
        template.put("target", target.toString().toLowerCase());
        template.put("format", "text");


        TextDto textDto = webClient
                .post()
                .uri("/translate")
                .bodyValue(template)
                .retrieve()
                .bodyToMono(TextDto.class)
                .block();
        log.info("Text translated. Source: {}, Target: {}", translateDto.getSource(), target);
        return textDto;
    }
}
