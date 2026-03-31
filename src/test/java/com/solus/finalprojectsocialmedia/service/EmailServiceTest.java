package com.solus.finalprojectsocialmedia.service;

import com.solus.finalprojectsocialmedia.auth.MyUserDetails;
import com.solus.finalprojectsocialmedia.dto.request.MailOtpDto;
import com.solus.finalprojectsocialmedia.enums.OtpCodeType;
import com.solus.finalprojectsocialmedia.exception.AlreadyExistsException;
import com.solus.finalprojectsocialmedia.exception.EmailException;
import com.solus.finalprojectsocialmedia.model.User;
import com.solus.finalprojectsocialmedia.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.ValueOperations;
import org.springframework.mail.MailSender;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;


import java.util.concurrent.TimeUnit;

import static org.mockito.Mockito.*;


@ExtendWith(MockitoExtension.class)
class EmailServiceTest {
    @Mock
    private StringRedisTemplate stringRedisTemplate;
    @Mock
    private RedisTemplate<String, User> redisTemplate;
    @Mock
    private ValueOperations<String, User> valueOperations;
    @Mock
    private ValueOperations<String, String> stringValueOperations;
    @Mock
    private MailSender mailSender;
    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private EmailService emailService;




    // SEND OTP REGISTER

    @Test
    void sendOtpRegister_success() {
        String email = "email";


        when(userRepository.existsByEmail(email)).thenReturn(false);
        when(stringRedisTemplate.hasKey("register:" + email)).thenReturn(false);
        when(stringRedisTemplate.opsForValue()).thenReturn(stringValueOperations);

        emailService.sendOtpForRegister(email);

        verify(userRepository).existsByEmail(email);
        verify(stringRedisTemplate).hasKey("register:" + email);
        verify(stringValueOperations).set(eq("register:" + email), anyString(), eq(5L), eq(TimeUnit.MINUTES));

    }


    @Test
    void sendOtpForRegister_emailAlreadyExists_shouldThrowAlreadyExistsException() {

        String email = "email";


        when(userRepository.existsByEmail(email)).thenReturn(true);

        AlreadyExistsException exception = assertThrows(AlreadyExistsException.class,
                () -> emailService.sendOtpForRegister(email));

        assertEquals("bu email artiq istifade olunur", exception.getMessage());

        verify(userRepository).existsByEmail(email);
        verify(stringRedisTemplate, never()).hasKey("register:" + email);
        verify(stringValueOperations, never()).set(eq("register:" + email), anyString(), eq(500L), eq(TimeUnit.SECONDS));
    }

    @Test
    void sendOtpForRegister_emailAlreadyInRegisterProcess_shouldThrowAlreadyExistsException() {
        String email = "email";


        when(userRepository.existsByEmail(email)).thenReturn(false);
        when(stringRedisTemplate.hasKey("register:" + email)).thenReturn(true);

        AlreadyExistsException exception = assertThrows(AlreadyExistsException.class,
                () -> emailService.sendOtpForRegister(email));

        assertEquals("bu email hazirda basqa bir registerde istifade olunur", exception.getMessage());

        verify(userRepository).existsByEmail(email);
        verify(stringRedisTemplate).hasKey("register:" + email);
        verify(stringValueOperations, never()).set(eq("register:" + email), anyString(), eq(500L), eq(TimeUnit.SECONDS));

    }


    // SEND OTP FOR CHANGE EMAIL

    @Test
    void sendOtpForChangeEmail_success() {
        String email = "email";

        when(stringRedisTemplate.hasKey("changeEmail:" + email)).thenReturn(false);
        when(stringRedisTemplate.opsForValue()).thenReturn(stringValueOperations);

        emailService.sendOtpForChangeEmail(email);

        verify(stringRedisTemplate).hasKey("changeEmail:" + email);
        verify(stringValueOperations).set(eq("changeEmail:" + email), anyString(), eq(5L), eq(TimeUnit.MINUTES));

    }

    @Test
    void sendOtpForChangeEmail_emailAlreadyInProcess_shouldThrowAlreadyExistsException() {
        String email = "email";

        when(stringRedisTemplate.hasKey("changeEmail:" + email)).thenReturn(true);

        AlreadyExistsException exception = assertThrows(AlreadyExistsException.class,
                () -> emailService.sendOtpForChangeEmail(email));

        assertEquals("bu email hazirda basqa bir prosesde istifade olunur", exception.getMessage());
        verify(stringRedisTemplate).hasKey("changeEmail:" + email);
        verify(stringValueOperations, never()).set(eq("changeEmail:" + email), anyString(), eq(500L), eq(TimeUnit.SECONDS));
    }


    //CHECK OTP CODE


    @Test
    void checkOtpCode_Register_Success() {
        MailOtpDto dto = new MailOtpDto();
        dto.setEmail("email");
        dto.setOtpCodeType(OtpCodeType.REGISTER);
        dto.setOtpCode("otpCode");

        User user = new User();
        user.setUsername("username");
        user.setId(1L);
        user.setEmail("email");

        // CRITICAL: Mock opsForValue() to return the same instance every time
        when(stringRedisTemplate.opsForValue()).thenReturn(stringValueOperations);
        when(stringValueOperations.get("register:" + dto.getEmail())).thenReturn("otpCode");

        // CRITICAL: Mock RedisTemplate opsForValue() to return valueOperations
        when(redisTemplate.opsForValue()).thenReturn(valueOperations);
        when(valueOperations.get("user:" + dto.getEmail())).thenReturn(user);

        // Mock userRepository
        when(userRepository.existsByUsername(user.getUsername())).thenReturn(false);
        when(userRepository.save(any(User.class))).thenReturn(user);

        // Execute
        emailService.checkOtpCode(dto);

        // Verify
        verify(stringValueOperations).get("register:" + dto.getEmail());
        verify(valueOperations).get("user:" + dto.getEmail());
        verify(userRepository).existsByUsername(user.getUsername());
        verify(userRepository).save(user);
    }





    @Test
    void checkOtpCode_shouldThrowException_whenRegisterOtpIsIncorrect() {
        MailOtpDto dto = new MailOtpDto();
        dto.setEmail("email");
        dto.setOtpCodeType(OtpCodeType.REGISTER);
        dto.setOtpCode("otpCode");
        User mockUser = new User();
        mockUser.setUsername("username");

        when(stringRedisTemplate.opsForValue()).thenReturn(stringValueOperations);
        when(stringValueOperations.get("register:" + dto.getEmail())).thenReturn("anotherOtpCode");

        EmailException exception = assertThrows(EmailException.class,
                () -> emailService.checkOtpCode(dto));


        assertEquals("yanlis kod daxil etdiniz", exception.getMessage());
        verify(stringValueOperations).get("register:" + dto.getEmail());
    }

    @Test
    void checkOtpCode_shouldThrowException_whenRegisterOtpIsNull() {
        MailOtpDto dto = new MailOtpDto();
        dto.setEmail("email");
        dto.setOtpCodeType(OtpCodeType.REGISTER);
        dto.setOtpCode(null);
        User mockUser = new User();
        mockUser.setUsername("username");

        when(stringRedisTemplate.opsForValue()).thenReturn(stringValueOperations);
        when(stringValueOperations.get("register:" + dto.getEmail())).thenThrow(NullPointerException.class);

        NullPointerException exception = assertThrows(NullPointerException.class,
                () -> emailService.checkOtpCode(dto));

        verify(stringValueOperations).get("register:" + dto.getEmail());

    }

    @Test
    void checkOtpCode_shouldThrowException_whenRedisReturnsNull_forRegister() {
        MailOtpDto dto = new MailOtpDto();
        dto.setEmail("email");
        dto.setOtpCodeType(OtpCodeType.REGISTER);
        dto.setOtpCode("otpCode");
        User mockUser = new User();
        mockUser.setUsername("username");

        when(stringRedisTemplate.opsForValue()).thenReturn(stringValueOperations);
        when(stringValueOperations.get("register:" + dto.getEmail())).thenReturn(null);

        EmailException exception = assertThrows(EmailException.class,
                () -> emailService.checkOtpCode(dto));


        assertEquals("yanlis kod daxil etdiniz", exception.getMessage());
        verify(stringValueOperations).get("register:" + dto.getEmail());
    }

    @Test
    void checkOtpCode_Change_Email_Success() {
        MailOtpDto dto = new MailOtpDto();
        dto.setEmail("email");
        dto.setOtpCodeType(OtpCodeType.CHANGE_EMAIL);
        dto.setOtpCode("otpCode");
        User mockUser = new User();
        mockUser.setUsername("username");

        MyUserDetails userDetails = mock(MyUserDetails.class);
        Authentication authentication = mock(Authentication.class);
        when(authentication.getPrincipal()).thenReturn(userDetails);
        SecurityContext securityContext = mock(SecurityContext.class);
        when(securityContext.getAuthentication()).thenReturn(authentication);
        SecurityContextHolder.setContext(securityContext);
        when(userDetails.getUser()).thenReturn(mockUser);

        when(stringRedisTemplate.opsForValue()).thenReturn(stringValueOperations);
        when(stringValueOperations.get("changeEmail:" + dto.getEmail())).thenReturn("otpCode");

        emailService.checkOtpCode(dto);


        verify(stringValueOperations).get("changeEmail:" + dto.getEmail());
    }

    @Test
    void checkOtpCode_shouldThrowException_whenChangeEmailOtpIsIncorrect() {
        MailOtpDto dto = new MailOtpDto();
        dto.setEmail("email");
        dto.setOtpCodeType(OtpCodeType.CHANGE_EMAIL);
        dto.setOtpCode("otpCode");
        User mockUser = new User();
        mockUser.setUsername("username");


        when(stringRedisTemplate.opsForValue()).thenReturn(stringValueOperations);
        when(stringValueOperations.get("changeEmail:" + dto.getEmail())).thenReturn("anotherOtpCode");

        EmailException exception = assertThrows(EmailException.class,
                () -> emailService.checkOtpCode(dto));


        assertEquals("yanlis kod daxil etdiniz", exception.getMessage());
        verify(stringValueOperations).get("changeEmail:" + dto.getEmail());


    }

    @Test
    void checkOtpCode_shouldThrowException_whenRedisReturnsNull_forChangeEmail() {
        MailOtpDto dto = new MailOtpDto();
        dto.setEmail("email");
        dto.setOtpCodeType(OtpCodeType.CHANGE_EMAIL);
        dto.setOtpCode("otpCode");
        User mockUser = new User();
        mockUser.setUsername("username");


        when(stringRedisTemplate.opsForValue()).thenReturn(stringValueOperations);
        when(stringValueOperations.get("changeEmail:" + dto.getEmail())).thenReturn(null);

        EmailException exception = assertThrows(EmailException.class,
                () -> emailService.checkOtpCode(dto));


        assertEquals("yanlis kod daxil etdiniz", exception.getMessage());
        verify(stringValueOperations).get("changeEmail:" + dto.getEmail());

    }

    @Test
    void checkOtpCode_shouldThrowException_whenChangeEmailOtpIsNull() {
        MailOtpDto dto = new MailOtpDto();
        dto.setEmail("email");
        dto.setOtpCodeType(OtpCodeType.CHANGE_EMAIL);
        dto.setOtpCode(null);
        User mockUser = new User();
        mockUser.setUsername("username");


        when(stringRedisTemplate.opsForValue()).thenReturn(stringValueOperations);
        when(stringValueOperations.get("changeEmail:" + dto.getEmail())).thenThrow(NullPointerException.class);

        NullPointerException exception = assertThrows(NullPointerException.class,
                () -> emailService.checkOtpCode(dto));


        verify(stringValueOperations).get("changeEmail:" + dto.getEmail());

    }


}


