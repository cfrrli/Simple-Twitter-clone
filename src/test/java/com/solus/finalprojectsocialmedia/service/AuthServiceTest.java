package com.solus.finalprojectsocialmedia.service;

import com.solus.finalprojectsocialmedia.auth.MyUserDetails;
import com.solus.finalprojectsocialmedia.auth.MyUserDetailsService;
import com.solus.finalprojectsocialmedia.dto.request.TokenPairDto;
import com.solus.finalprojectsocialmedia.dto.request.*;
import com.solus.finalprojectsocialmedia.exception.*;
import com.solus.finalprojectsocialmedia.model.User;
import com.solus.finalprojectsocialmedia.repository.UserRepository;
import com.solus.finalprojectsocialmedia.util.CustomMongoTemplate;
import com.solus.finalprojectsocialmedia.util.JwtUtil;
import io.jsonwebtoken.JwtException;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.core.ValueOperations;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

import java.time.LocalDate;
import java.util.Optional;
import java.util.concurrent.TimeUnit;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;


@ExtendWith(MockitoExtension.class)
class AuthServiceTest {

    @Mock
    private UserRepository userRepository;
    @Mock
    private BCryptPasswordEncoder encoder;
    @Mock
    private RedisTemplate<String, User> redisTemplate;
    @Mock
    private ValueOperations<String, User> valueOperations;
    @Mock
    private CustomMongoTemplate mongoTemplate;
    @Mock
    private AuthenticationManager authenticationManager;
    @Mock
    private JwtUtil jwtUtil;
    @Mock
    private EmailService emailService;
    @Mock
    private MyUserDetailsService myUserDetailsService;

    private LoginDto loginDto;
    private MyUserDetails userDetails;
    private Authentication authentication;
    private TokenPairDto tokenPairDto;


    @InjectMocks
    private AuthService authService;

    @BeforeEach
    void setUp() {
        userDetails = mock(MyUserDetails.class);
        authentication = mock(Authentication.class);
    }

    @AfterEach
    void tearDown() {
        userDetails = null;
        authentication = null;
    }

    //LOGIN METOD

    @Test
    void login_success() {
        //GIVEN
        loginDto = new LoginDto();
        loginDto.setUsername("Oguz");
        loginDto.setPassword("12");

        when(authentication.getPrincipal()).thenReturn(userDetails);

        tokenPairDto = new TokenPairDto();
        tokenPairDto.setJwtToken("token");
        tokenPairDto.setRefreshToken("refresh");

        //WHEN
        when(authenticationManager.authenticate(any(UsernamePasswordAuthenticationToken.class))).thenReturn(authentication);

        when(jwtUtil.generatePairToken(userDetails)).thenReturn(tokenPairDto);

        //THEN
        TokenPairDto result = authService.login(loginDto);

        assertNotNull(result);
        assertEquals(tokenPairDto.getJwtToken(), result.getJwtToken());
        assertEquals(tokenPairDto.getRefreshToken(), result.getRefreshToken());

        verify(authenticationManager, times(1))
                .authenticate(any(UsernamePasswordAuthenticationToken.class));
        verify(jwtUtil, times(1))
                .generatePairToken(userDetails);


    }

    @Test
    void testLogin_WithInvalidPassword_ShouldThrowBadCredentialsException() {
        //GIVEN
        loginDto = new LoginDto();
        loginDto.setUsername("Oguz");
        loginDto.setPassword("12");


        when(authenticationManager.authenticate(any(UsernamePasswordAuthenticationToken.class)))
                .thenThrow(new BadCredentialsException("wrong password"));

        BadCredentialsException exception = assertThrows(
                BadCredentialsException.class,
                () -> authService.login(loginDto));

        assertEquals("wrong password", exception.getMessage());
        verify(authenticationManager, times(1))
                .authenticate(any(UsernamePasswordAuthenticationToken.class));
        verify(jwtUtil, never()).generatePairToken(any());

    }


    @Test
    void testLogin_WithNonExistentUser_ShouldThrowUsernameNotFoundException() {
        //GIVEN
        loginDto = new LoginDto();
        loginDto.setUsername("Oguz");
        loginDto.setPassword("12");

        when(authenticationManager.authenticate(any(UsernamePasswordAuthenticationToken.class)))
                .thenThrow(new UsernameNotFoundException("Username not found"));

        UsernameNotFoundException exception = assertThrows(
                UsernameNotFoundException.class,
                () -> authService.login(loginDto));

        assertEquals("Username not found", exception.getMessage());

        verify(authenticationManager, times(1))
                .authenticate(any(UsernamePasswordAuthenticationToken.class));

        verify(jwtUtil, never()).generatePairToken(any());
    }


    //REGISTER TEST

    @Test
    void register_success() {
        //GIVE
        RegisterDto registerDto = new RegisterDto();
        registerDto.setUsername("Oguz");
        registerDto.setPassword("12");
        registerDto.setEmail("a@mail.com");
        registerDto.setBirthDate(LocalDate.of(2002, 6, 9));

        when(userRepository.existsByUsername(registerDto.getUsername()))
                .thenReturn(false);
        when(userRepository.existsByEmail(registerDto.getEmail()))
                .thenReturn(false);
        when((emailService.isBlocked(registerDto.getEmail())))
                .thenReturn(false);
        when(encoder.encode(registerDto.getPassword()))
                .thenReturn("encode_password");
        when(redisTemplate.opsForValue()).thenReturn(valueOperations);


        authService.register(registerDto);


        verify(userRepository, times(1))
                .existsByUsername(registerDto.getUsername());
        verify(userRepository, times(1))
                .existsByEmail(registerDto.getEmail());
        verify(emailService, times(1))
                .isBlocked(registerDto.getEmail());
        verify(encoder, times(1))
                .encode(registerDto.getPassword());
        verify(valueOperations, times(1))
                .set(eq("user:" + registerDto.getEmail()),
                        any(User.class),
                        eq(3L),
                        eq(TimeUnit.MINUTES));

        verify(emailService, times(1))
                .sendOtpForRegister(registerDto.getEmail());
    }

    @Test
    void register_withExistingUsername_shouldThrowUsernameAlreadyExistsException() {
        RegisterDto registerDto = new RegisterDto();
        registerDto.setUsername("Oguz");
        registerDto.setPassword("12");
        registerDto.setEmail("a@mail.com");
        registerDto.setBirthDate(LocalDate.of(2002, 6, 9));

        when(userRepository.existsByUsername(registerDto.getUsername()))
                .thenReturn(true);

        UsernameAlreadyExistsException exception = assertThrows(
                UsernameAlreadyExistsException.class,
                () -> authService.register(registerDto));

        assertEquals("bu username istifade olunur", exception.getMessage());

        verify(userRepository, times(1))
                .existsByUsername(registerDto.getUsername());
        verify(userRepository, never())
                .existsByEmail(registerDto.getEmail());
        verify(emailService, never())
                .isBlocked(registerDto.getEmail());
        verify(encoder, never())
                .encode(registerDto.getPassword());
        verify(valueOperations, never())
                .set(eq("user:" + registerDto.getEmail()),
                        any(User.class),
                        eq(3L),
                        eq(TimeUnit.MINUTES));
        verify(emailService, never())
                .sendOtpForRegister(registerDto.getEmail());

    }


    @Test
    void register_withExistingEmail_shouldThrowAlreadyExistsException() {

        //GIVE
        RegisterDto registerDto = new RegisterDto();
        registerDto.setUsername("Oguz");
        registerDto.setPassword("12");
        registerDto.setEmail("a@mail.com");
        registerDto.setBirthDate(LocalDate.of(2002, 6, 9));

        when(userRepository.existsByUsername(registerDto.getUsername()))
                .thenReturn(false);
        when(userRepository.existsByEmail(registerDto.getEmail()))
                .thenReturn(true);

        AlreadyExistsException exception = assertThrows(AlreadyExistsException.class,
                () -> authService.register(registerDto));


        assertEquals("bu email istifade olunur", exception.getMessage());
        verify(userRepository, times(1))
                .existsByUsername(registerDto.getUsername());
        verify(userRepository, times(1))
                .existsByEmail(registerDto.getEmail());
        verify(emailService, never())
                .isBlocked(registerDto.getEmail());
        verify(encoder, never())
                .encode(registerDto.getPassword());
        verify(valueOperations, never())
                .set(eq("user:" + registerDto.getEmail()),
                        any(User.class),
                        eq(3L),
                        eq(TimeUnit.MINUTES));
        verify(emailService, never())
                .sendOtpForRegister(registerDto.getEmail());

    }

    @Test
    void register_withBlockedEmail_shouldThrowEmailException() {

        //GIVE
        RegisterDto registerDto = new RegisterDto();
        registerDto.setUsername("Oguz");
        registerDto.setPassword("12");
        registerDto.setEmail("a@mail.com");
        registerDto.setBirthDate(LocalDate.of(2002, 6, 9));

        when(userRepository.existsByUsername(registerDto.getUsername()))
                .thenReturn(false);
        when(userRepository.existsByEmail(registerDto.getEmail()))
                .thenReturn(false);
        when(emailService.isBlocked(registerDto.getEmail()))
                .thenReturn(true);

        EmailException exception = assertThrows(EmailException.class,
                () -> authService.register(registerDto));

        assertEquals(registerDto.getEmail() + "bir muddetlik bloklanmisdir. Bir muddet sonra yene yoxlayin",
                exception.getMessage());
        verify(userRepository, times(1))
                .existsByUsername(registerDto.getUsername());
        verify(userRepository, times(1))
                .existsByEmail(registerDto.getEmail());
        verify(emailService, times(1))
                .isBlocked(registerDto.getEmail());
        verify(encoder, never())
                .encode(registerDto.getPassword());
        verify(valueOperations, never())
                .set(eq("user:" + registerDto.getEmail()),
                        any(User.class),
                        eq(3L),
                        eq(TimeUnit.MINUTES));
        verify(emailService, never())
                .sendOtpForRegister(registerDto.getEmail());

    }


    //REFRESH_TOKEN

    @Test
    void getRefreshToken_success() {
        tokenPairDto = new TokenPairDto();
        tokenPairDto.setJwtToken("token");
        tokenPairDto.setRefreshToken("getRefreshToken");
        MyUserDetails myUserDetails = mock(MyUserDetails.class);

        when(jwtUtil.isTokenExpiredIgnoreException(tokenPairDto.getJwtToken()))
                .thenReturn(true);
        when(jwtUtil.refreshAccessToken(tokenPairDto.getRefreshToken()))
                .thenReturn("username");
        when(myUserDetailsService.loadUserByUsername("username"))
                .thenReturn(myUserDetails);

        TokenPairDto newTokenPairDto = new TokenPairDto("newToken", "newRefreshToeken");
        when(jwtUtil.generatePairToken(myUserDetails))
                .thenReturn(newTokenPairDto);

        TokenPairDto result = authService.getRefreshToken(tokenPairDto);

        assertNotNull(result);
        assertEquals(newTokenPairDto.getJwtToken(), result.getJwtToken());
        assertEquals(newTokenPairDto.getRefreshToken(), result.getRefreshToken());

        verify(jwtUtil, times(1))
                .isTokenExpiredIgnoreException(tokenPairDto.getJwtToken());
        verify(jwtUtil, times(1))
                .refreshAccessToken(tokenPairDto.getRefreshToken());
        verify(myUserDetailsService, times(1))
                .loadUserByUsername("username");
        verify(jwtUtil, times(1))
                .generatePairToken(myUserDetails);
    }


    @Test
    void getRefreshToken_withNonExpiredAccessToken_shouldThrowJwtException() {
        tokenPairDto = new TokenPairDto();
        tokenPairDto.setJwtToken("token");
        tokenPairDto.setRefreshToken("getRefreshToken");

        when(jwtUtil.isTokenExpiredIgnoreException(tokenPairDto.getJwtToken()))
                .thenReturn(false);

        JwtException exception = assertThrows(JwtException.class,
                () -> authService.getRefreshToken(tokenPairDto));

        assertEquals("access tokenin vaxti bitmeyib", exception.getMessage());
        verify(jwtUtil, times(1))
                .isTokenExpiredIgnoreException(tokenPairDto.getJwtToken());

    }

    @Test
    void refreshToken_shouldLoadUserByUsernameFromGetRefreshToken() {
        tokenPairDto = new TokenPairDto();
        tokenPairDto.setJwtToken("token");
        tokenPairDto.setRefreshToken("getRefreshToken");
        MyUserDetails myUserDetails = mock(MyUserDetails.class);

        when(jwtUtil.isTokenExpiredIgnoreException(tokenPairDto.getJwtToken()))
                .thenReturn(true);
        when(jwtUtil.refreshAccessToken(tokenPairDto.getRefreshToken()))
                .thenReturn(null);
        when(myUserDetailsService.loadUserByUsername(null))
                .thenThrow(new NullPointerException("username is null"));

        assertThrows(NullPointerException.class,
                () -> authService.getRefreshToken(tokenPairDto));


        verify(jwtUtil, times(1))
                .isTokenExpiredIgnoreException(tokenPairDto.getJwtToken());
        verify(jwtUtil, times(1))
                .refreshAccessToken(tokenPairDto.getRefreshToken());
        verify(myUserDetailsService, times(1))
                .loadUserByUsername(null);
        verify(jwtUtil, never())
                .generatePairToken(myUserDetails);

    }


    // DELETE USER TEST

    @Test
    void deleteAccount_success() {

        Long userId = 1L;

        PasswordDto passwordDto = new PasswordDto();
        passwordDto.setPassword("password");
        passwordDto.setRePassword("password");

        User user = new User();
        user.setId(userId);
        user.setUsername("username");
        user.setPassword("encodedPassword");

        when(userRepository.findById(userId))
                .thenReturn(Optional.of(user));

        when(encoder.matches(anyString(), anyString()))
                .thenReturn(true);

        doNothing().when(userRepository).delete(user);
        doNothing().when(mongoTemplate).detelePostOfUser(userId);

        authService.deleteUser(userId, passwordDto);

        verify(userRepository, times(1))
                .delete(user);
        verify(mongoTemplate, times(1))
                .detelePostOfUser(userId);
    }


    @Test
    void deleteUser_whenUserNotFound_shouldThrowNotFoundException() {

        Long userId = 1L;
        PasswordDto dto = new PasswordDto();

        when(userRepository.findById(userId))
                .thenReturn(Optional.empty());

        assertThrows(NotFoundException.class,
                () -> authService.deleteUser(userId, dto));

        verify(userRepository, never()).delete(any());
    }


    @Test
    void deleteUser_whenPasswordsDoNotMatch_shouldThrowInvalidPasswordException() {

        Long userId = 1L;

        PasswordDto dto = new PasswordDto();
        dto.setPassword("123");
        dto.setRePassword("456");

        User user = new User();
        user.setPassword("encoded");

        when(userRepository.findById(userId))
                .thenReturn(Optional.of(user));

        assertThrows(InvalidPasswordException.class,
                () -> authService.deleteUser(userId, dto));

        verify(userRepository, never()).delete(any());
    }


    @Test
    void deleteUser_whenPasswordIsIncorrect_shouldThrowInvalidPasswordException() {

        Long userId = 1L;

        PasswordDto dto = new PasswordDto();
        dto.setPassword("123");
        dto.setRePassword("123");

        User user = new User();
        user.setPassword("encoded");

        when(userRepository.findById(userId))
                .thenReturn(Optional.of(user));

        when(encoder.matches(anyString(), anyString()))
                .thenReturn(false);

        assertThrows(InvalidPasswordException.class,
                () -> authService.deleteUser(userId, dto));

        verify(userRepository, never()).delete(any());
    }


    //CHANGE PASSWORD
    @Test
    void changePassword_success() {

        Long userId = 1L;

        ChangePasswordDto dto = new ChangePasswordDto();
        dto.setPassword("new");
        dto.setRePassword("new");
        dto.setOldPassword("old");

        User user = new User();
        user.setUsername("username");
        user.setPassword("encodedOld");

        when(userRepository.findById(userId))
                .thenReturn(Optional.of(user));

        when(encoder.matches("old", "encodedOld"))
                .thenReturn(true);

        when(encoder.encode("new"))
                .thenReturn("encodedNew");

        when(userRepository.save(user))
                .thenReturn(user);

        authService.changePassword(userId, dto);

        verify(encoder).encode("new");
        verify(userRepository).save(user);
    }


    @Test
    void changePassword_whenUserNotFound_shouldThrowNotFoundException() {
        Long userId = 1L;
        ChangePasswordDto dto = new ChangePasswordDto();
        dto.setPassword("new");
        dto.setRePassword("new");
        dto.setOldPassword("old");


        when(userRepository.findById(userId)).thenReturn(Optional.empty());

        NotFoundException exception = assertThrows(NotFoundException.class, () -> authService.changePassword(userId, dto));

        assertEquals("user tapilmadi", exception.getMessage());

        verify(userRepository, times(1)).findById(userId);


    }


    @Test
    void changePassword_whenOldPasswordIsIncorrect_shouldThrowInvalidPasswordException() {
        Long userId = 1L;
        ChangePasswordDto dto = new ChangePasswordDto();
        dto.setPassword("new");
        dto.setRePassword("new");
        dto.setOldPassword("old");

        User user = new User();
        user.setUsername("username");
        user.setPassword("encodedOld");

        when(userRepository.findById(userId))
                .thenReturn(Optional.of(user));

        when(encoder.matches("old", "encodedOld"))
                .thenReturn(false);

        InvalidPasswordException exception = assertThrows(InvalidPasswordException.class,
                () -> authService.changePassword(userId, dto));

        assertEquals("yanlis sifre", exception.getMessage());


        verify(userRepository, times(1))
                .findById(userId);
        verify(encoder, times(1))
                .matches("old", "encodedOld");

        verify(userRepository, never())
                .save(user);
    }


    //CHANGE USERNAME

    @Test
    void changeUsername_success() {
        Long userId = 1L;
        String rawPassword = "password";
        String newUsername = "newUsername";
        String encodedPassword = "encodePass";
        ChangeUsernameDto dto = new ChangeUsernameDto();
        dto.setPassword(rawPassword);
        dto.setNewUsername(newUsername);
        User user = new User();
        user.setUsername("oldUsername");
        user.setPassword(encodedPassword);
        Authentication authentication = mock(Authentication.class);
        MyUserDetails myUserDetails = mock(MyUserDetails.class);
        TokenPairDto expectedToken = new TokenPairDto("access-token", "refresh-token");

        when(userRepository.findById(userId)).thenReturn(Optional.of(user));
        when(encoder.matches(rawPassword, encodedPassword)).thenReturn(true);
        when(userRepository.existsByUsername(newUsername)).thenReturn(false);
        when(authenticationManager.authenticate(any(UsernamePasswordAuthenticationToken.class)))
                .thenReturn(authentication);
        when(authentication.getPrincipal()).thenReturn(myUserDetails);
        when(jwtUtil.generatePairToken(myUserDetails)).thenReturn(expectedToken);

        TokenPairDto result = authService.changeUsername(userId, dto);

        assertNotNull(result);
        assertEquals(newUsername, user.getUsername());
        verify(userRepository).findById(userId);
        verify(userRepository).existsByUsername(newUsername);
        verify(mongoTemplate).updateUsername(userId, newUsername);
        verify(userRepository).save(user);
        verify(authenticationManager).authenticate(any(UsernamePasswordAuthenticationToken.class));
    }

    @Test
    void changeUsername_whenUserNotFound_shouldThrowNotFoundException() {

        Long userId = 1L;
        ChangeUsernameDto dto = new ChangeUsernameDto();
        dto.setPassword("password");
        dto.setNewUsername("username");
        when(userRepository.findById(userId)).thenReturn(Optional.empty());

        NotFoundException exception = assertThrows(NotFoundException.class,
                () -> authService.changeUsername(userId, dto));

        assertEquals("user tapilmadi", exception.getMessage());

        verify(userRepository, times(1))
                .findById(userId);
        verify(encoder, never())
                .matches(dto.getPassword(), "encodePassword");
        verify(userRepository, never())
                .existsByUsername(dto.getNewUsername());
        verify(mongoTemplate, never())
                .updateUsername(userId, dto.getNewUsername());
        verify(userRepository, never())
                .save(any(User.class));


    }

    @Test
    void changeUsername_whenPasswordIsIncorrect_shouldThrowInvalidPasswordException() {
        Long userId = 1L;
        ChangeUsernameDto dto = new ChangeUsernameDto();
        dto.setPassword("password");
        dto.setNewUsername("username");
        User user = new User();
        user.setPassword("encodePass");


        when(userRepository.findById(userId)).thenReturn(Optional.of(user));
        when(encoder.matches(dto.getPassword(), user.getPassword())).thenReturn(false);


        InvalidPasswordException exception = assertThrows(InvalidPasswordException.class,
                () -> authService.changeUsername(userId, dto));

        assertEquals("yanlis sifre", exception.getMessage());

        verify(userRepository, times(1))
                .findById(userId);
        verify(encoder).matches(dto.getPassword(), user.getPassword());
        verify(userRepository, never())
                .existsByUsername(dto.getNewUsername());
        verify(mongoTemplate, never())
                .updateUsername(userId, dto.getNewUsername());
        verify(userRepository, never())
                .save(any(User.class));


    }

    @Test
    void changeUsername_whenUsernameAlreadyExists_shouldThrowUsernameAlreadyExistsException() {

        Long userId = 1L;
        ChangeUsernameDto dto = new ChangeUsernameDto();
        dto.setPassword("password");
        dto.setNewUsername("new_username");
        User user = new User();
        user.setUsername("old_username");
        user.setPassword("encodePass");


        when(userRepository.findById(userId)).thenReturn(Optional.of(user));
        when(encoder.matches(dto.getPassword(), user.getPassword())).thenReturn(true);
        when(userRepository.existsByUsername(dto.getNewUsername())).thenReturn(true);


        UsernameAlreadyExistsException exception = assertThrows(UsernameAlreadyExistsException.class,
                () -> authService.changeUsername(userId, dto));

        assertEquals("username artiq islenir", exception.getMessage());

        verify(userRepository, times(1))
                .findById(userId);
        verify(encoder).matches(dto.getPassword(), user.getPassword());
        verify(userRepository).existsByUsername(dto.getNewUsername());
        verify(mongoTemplate, never())
                .updateUsername(userId, dto.getNewUsername());
        verify(userRepository, never())
                .save(any(User.class));

    }


    //CHANGE EMAIL

    @Test
    void changeEmail_success() {
        Long userId = 1L;
        String password = "pass";
        ChangeEmailRequest dto = new ChangeEmailRequest();
        dto.setPassword("password");
        dto.setEmail("new_email");

        when(userRepository.getPassword(userId)).thenReturn(password);
        when(encoder.matches(dto.getPassword(), password)).thenReturn(true);
        when(userRepository.existsByEmail(dto.getEmail())).thenReturn(false);
        doNothing().when(emailService).sendOtpForChangeEmail(dto.getEmail());

        authService.changeEmail(userId, dto);

        verify(userRepository).getPassword(userId);
        verify(encoder).matches(dto.getPassword(), password);
        verify(userRepository).existsByEmail(dto.getEmail());
        verify(emailService).sendOtpForChangeEmail(dto.getEmail());
    }

    @Test
    void changeEmail_whenPasswordIsIncorrect_shouldThrowInvalidPasswordException() {
        Long userId = 1L;
        String password = "pass";
        ChangeEmailRequest dto = new ChangeEmailRequest();
        dto.setPassword("password");
        dto.setEmail("new_email");

        when(userRepository.getPassword(userId)).thenReturn(password);
        when(encoder.matches(dto.getPassword(), password)).thenReturn(false);

        InvalidPasswordException exception = assertThrows(InvalidPasswordException.class,
                () -> authService.changeEmail(userId, dto));

        assertEquals("wrong password", exception.getMessage());

        verify(userRepository).getPassword(userId);
        verify(encoder).matches(dto.getPassword(), password);
        verify(userRepository, never()).existsByEmail(dto.getEmail());
        verify(emailService, never()).sendOtpForChangeEmail(dto.getEmail());
    }

    @Test
    void changeEmail_whenEmailAlreadyExists_shouldThrowAlreadyExistsException() {
        Long userId = 1L;
        String password = "pass";
        ChangeEmailRequest dto = new ChangeEmailRequest();
        dto.setPassword("password");
        dto.setEmail("new_email");

        when(userRepository.getPassword(userId)).thenReturn(password);
        when(encoder.matches(dto.getPassword(), password)).thenReturn(true);
        when(userRepository.existsByEmail(dto.getEmail())).thenReturn(true);


        AlreadyExistsException exception = assertThrows(AlreadyExistsException.class,
                () -> authService.changeEmail(userId, dto));

        assertEquals("email already used", exception.getMessage());

        verify(userRepository).getPassword(userId);
        verify(encoder).matches(dto.getPassword(), password);
        verify(userRepository).existsByEmail(dto.getEmail());
        verify(emailService, never()).sendOtpForChangeEmail(dto.getEmail());
    }

    //LOGOUT

    @Test
    void logout_success() {
        // 1️⃣ User
        User user = new User();
        user.setUsername("username");

        MyUserDetails userDetails = mock(MyUserDetails.class);
        when(userDetails.getUser()).thenReturn(user);

        Authentication authentication = mock(Authentication.class);
        when(authentication.getPrincipal()).thenReturn(userDetails);


        SecurityContext securityContext = mock(SecurityContext.class);
        when(securityContext.getAuthentication()).thenReturn(authentication);

        SecurityContextHolder.setContext(securityContext);

        doNothing().when(jwtUtil).deleteRefleshTokenByUser(user.getUsername());

        authService.logout();

        verify(userDetails).getUser();
        verify(jwtUtil).deleteRefleshTokenByUser(user.getUsername());
    }

    @Test
    void logout_whenPrincipalIsNull_shouldThrowException() {
        Authentication authentication = mock(Authentication.class);
        when(authentication.getPrincipal()).thenReturn(null);

        SecurityContext securityContext = mock(SecurityContext.class);
        when(securityContext.getAuthentication()).thenReturn(authentication);
        SecurityContextHolder.setContext(securityContext);

        assertThrows(NullPointerException.class, () -> authService.logout());

        verify(jwtUtil, never()).deleteRefleshTokenByUser(anyString());
    }

    @Test
    void logout_whenAuthenticationIsNull_shouldThrowException() {
        SecurityContext securityContext = mock(SecurityContext.class);
        when(securityContext.getAuthentication()).thenReturn(null);
        SecurityContextHolder.setContext(securityContext);

        assertThrows(NullPointerException.class, () -> authService.logout());

        verify(jwtUtil, never()).deleteRefleshTokenByUser(anyString());
    }

    @Test
    void logout_whenSecurityContextIsNull_shouldThrowException() {
        SecurityContextHolder.clearContext();

        assertThrows(NullPointerException.class, () -> authService.logout());
    }


}


















