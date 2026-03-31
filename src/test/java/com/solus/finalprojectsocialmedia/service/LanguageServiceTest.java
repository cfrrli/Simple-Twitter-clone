package com.solus.finalprojectsocialmedia.service;

import com.github.pemistahl.lingua.api.IsoCode639_1;
import com.github.pemistahl.lingua.api.Language;
import com.github.pemistahl.lingua.api.LanguageDetector;
import com.solus.finalprojectsocialmedia.dto.request.TranslateDto;
import com.solus.finalprojectsocialmedia.dto.response.TextDto;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;

import java.util.HashMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class LanguageServiceTest {
    @Mock
    WebClient webClient;

    @Mock
    WebClient.RequestBodyUriSpec requestBodyUriSpec;

    @Mock
    WebClient.RequestBodySpec requestBodySpec;

    @Mock
    WebClient.RequestHeadersSpec<?> requestHeadersSpec;

    @Mock
    WebClient.ResponseSpec responseSpec;

    @Mock
    private LanguageDetector languageDetector;


    @InjectMocks
    private LanguageService languageService;

    // DETECT

    @Test
    void detect_Success() {
        String text = "text";
        Language language = Language.AZERBAIJANI;
        IsoCode639_1 isoCode = IsoCode639_1.AZ;


        when(languageDetector.detectLanguageOf(text)).thenReturn(language);

        IsoCode639_1 result = languageService.detect(text);

        assertEquals(isoCode, result);
        verify(languageDetector).detectLanguageOf(text);

    }

    @Test
    void detect_CantFindLanguage() {
        String text = "text";
        Language language = Language.UNKNOWN;
        IsoCode639_1 isoCode = IsoCode639_1.NONE;


        when(languageDetector.detectLanguageOf(text)).thenReturn(language);

        IsoCode639_1 result = languageService.detect(text);

        assertEquals(isoCode, result);
        verify(languageDetector).detectLanguageOf(text);


    }

    //TRANSLATE TEXT

    @Test
    void translateText_success() {

        TranslateDto dto = new TranslateDto();
        dto.setText("Hello");
        dto.setSource(IsoCode639_1.EN);

        TextDto response = new TextDto();
        response.setTranslatedText("Salam");

        when(webClient.post()).thenReturn(requestBodyUriSpec);
        when(requestBodyUriSpec.uri("/translate")).thenReturn(requestBodySpec);

        when(requestBodySpec.bodyValue(any()))
                .thenReturn((WebClient.RequestHeadersSpec) requestHeadersSpec);

        when(requestHeadersSpec.retrieve()).thenReturn(responseSpec);

        when(responseSpec.bodyToMono(TextDto.class))
                .thenReturn(Mono.just(response));

        TextDto result = languageService.translateText(IsoCode639_1.AZ, dto);

        assertNotNull(result);
        assertEquals("Salam", result.getTranslatedText());

    }

    @Test
    void translateText_apiError() {

        TranslateDto dto = new TranslateDto();
        dto.setText("Hello");
        dto.setSource(IsoCode639_1.EN);

        when(webClient.post()).thenReturn(requestBodyUriSpec);
        when(requestBodyUriSpec.uri("/translate")).thenReturn(requestBodySpec);

        when(requestBodySpec.bodyValue(any()))
                .thenReturn((WebClient.RequestHeadersSpec) requestHeadersSpec);

        when(requestHeadersSpec.retrieve()).thenReturn(responseSpec);

        when(responseSpec.bodyToMono(TextDto.class))
                .thenReturn(Mono.error(new RuntimeException("API error")));

        RuntimeException exception = org.junit.jupiter.api.Assertions.assertThrows(
                RuntimeException.class,
                () -> languageService.translateText(IsoCode639_1.AZ, dto)
        );

        assertEquals("API error", exception.getMessage());
    }

    @Test
    void translateText_emptyResponse() {

        TranslateDto dto = new TranslateDto();
        dto.setText("Hello");
        dto.setSource(IsoCode639_1.EN);

        when(webClient.post()).thenReturn(requestBodyUriSpec);
        when(requestBodyUriSpec.uri("/translate")).thenReturn(requestBodySpec);

        when(requestBodySpec.bodyValue(any()))
                .thenReturn((WebClient.RequestHeadersSpec) requestHeadersSpec);

        when(requestHeadersSpec.retrieve()).thenReturn(responseSpec);

        when(responseSpec.bodyToMono(TextDto.class))
                .thenReturn(Mono.empty());

        TextDto result = languageService.translateText(IsoCode639_1.AZ, dto);

        assertEquals(null, result);
    }

    @Test
    void translateText_requestBodyCorrect() {

        TranslateDto dto = new TranslateDto();
        dto.setText("Hello");
        dto.setSource(IsoCode639_1.EN);

        TextDto response = new TextDto();
        response.setTranslatedText("Salam");

        ArgumentCaptor<Map<String, Object>> captor =
                ArgumentCaptor.forClass(Map.class);

        when(webClient.post()).thenReturn(requestBodyUriSpec);
        when(requestBodyUriSpec.uri("/translate")).thenReturn(requestBodySpec);

        when(requestBodySpec.bodyValue(any()))
                .thenReturn((WebClient.RequestHeadersSpec) requestHeadersSpec);

        when(requestHeadersSpec.retrieve()).thenReturn(responseSpec);

        when(responseSpec.bodyToMono(TextDto.class))
                .thenReturn(Mono.just(response));

        languageService.translateText(IsoCode639_1.AZ, dto);

        verify(requestBodySpec).bodyValue(captor.capture());

        Map<String, Object> body = captor.getValue();

        assertEquals("Hello", body.get("q"));
    }

    @Test
    void translateText_verifyWebClientCalled() {

        TranslateDto dto = new TranslateDto();
        dto.setText("Hello");
        dto.setSource(IsoCode639_1.EN);

        TextDto response = new TextDto();
        response.setTranslatedText("Salam");

        when(webClient.post()).thenReturn(requestBodyUriSpec);
        when(requestBodyUriSpec.uri("/translate")).thenReturn(requestBodySpec);

        when(requestBodySpec.bodyValue(any()))
                .thenReturn((WebClient.RequestHeadersSpec) requestHeadersSpec);

        when(requestHeadersSpec.retrieve()).thenReturn(responseSpec);

        when(responseSpec.bodyToMono(TextDto.class))
                .thenReturn(Mono.just(response));

        languageService.translateText(IsoCode639_1.AZ, dto);

        verify(webClient).post();
        verify(requestBodyUriSpec).uri("/translate");
    }


}