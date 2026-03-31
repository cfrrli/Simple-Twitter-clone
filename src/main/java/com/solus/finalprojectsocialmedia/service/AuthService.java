package com.solus.finalprojectsocialmedia.service;

import com.github.pemistahl.lingua.api.IsoCode639_1;
import com.solus.finalprojectsocialmedia.auth.MyUserDetails;
import com.solus.finalprojectsocialmedia.auth.MyUserDetailsService;
import com.solus.finalprojectsocialmedia.dto.request.TokenPairDto;
import com.solus.finalprojectsocialmedia.dto.request.*;
import com.solus.finalprojectsocialmedia.enums.Role;
import com.solus.finalprojectsocialmedia.exception.*;
import com.solus.finalprojectsocialmedia.model.User;
import com.solus.finalprojectsocialmedia.repository.UserRepository;
import com.solus.finalprojectsocialmedia.util.CustomMongoTemplate;
import com.solus.finalprojectsocialmedia.util.JwtUtil;
import io.jsonwebtoken.JwtException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.concurrent.TimeUnit;

@Slf4j
@RequiredArgsConstructor
@Service
public class AuthService {
    private final UserRepository userRepository;
    private final BCryptPasswordEncoder encoder;
    private final RedisTemplate<String, User> redisTemplate;
    private final CustomMongoTemplate mongoTemplate;
    private final AuthenticationManager authenticationManager;
    private final JwtUtil jwtUtil;
    private final EmailService emailService;
    private final MyUserDetailsService myUserDetailsService;

    public TokenPairDto login(LoginDto loginDto) {
        log.info("Login method started by username: {}", loginDto.getUsername());
        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(
                        loginDto.getUsername(),
                        loginDto.getPassword()
                )
        );
        MyUserDetails myUserDetails = (MyUserDetails) authentication.getPrincipal();
        TokenPairDto tokenPairDto = jwtUtil.generatePairToken(myUserDetails);
        log.info("login success bu username:{}", loginDto.getUsername());
        return tokenPairDto;
    }  //test ok


    public TokenPairDto getRefreshToken(TokenPairDto tokenPairDto) {
        log.debug("getRefreshToken method started");

        if (jwtUtil.isTokenExpiredIgnoreException(tokenPairDto.getJwtToken())) {
            String username = jwtUtil.refreshAccessToken(tokenPairDto.getRefreshToken());
            MyUserDetails myUserDetails = myUserDetailsService.loadUserByUsername(username);

            TokenPairDto dto = jwtUtil.generatePairToken(myUserDetails);
            log.debug("The token was successfully created.");
            return dto;
        } else {
            throw new JwtException("access tokenin vaxti bitmeyib");
        }
    }  //test ok

    public void register(RegisterDto registerDto) {
        log.info("register method started");

        if (userRepository.existsByUsername(registerDto.getUsername()))
            throw new UsernameAlreadyExistsException("bu username istifade olunur");
        if (userRepository.existsByEmail(registerDto.getEmail()))
            throw new AlreadyExistsException("bu email istifade olunur");
        if (emailService.isBlocked(registerDto.getEmail())) {
            throw new EmailException(registerDto.getEmail() + "bir muddetlik bloklanmisdir. Bir muddet sonra yene yoxlayin");
        }
        User user = User.builder()
                .username(registerDto.getUsername())
                .email(registerDto.getEmail())
                .password(encoder.encode(registerDto.getPassword()))
                .birthDate(registerDto.getBirthDate())
                .language(registerDto.getLanguage())
                .role(Role.USER)
                .build();

        redisTemplate.opsForValue().set("user:" + registerDto.getEmail(), user, 3, TimeUnit.MINUTES);
        log.info("The user who was waiting to register has been registered with Redis. Username: {}", user.getUsername());
        emailService.sendOtpForRegister(registerDto.getEmail());
        log.info("OTP code sent");
    }//  test ok

    public void deleteUser(Long userId, PasswordDto passwordDto) {
        log.info("deleteUser method started by user id: {}", userId);
        User user = userRepository.findById(userId).orElseThrow(() -> new NotFoundException("user tapilmadi"));
        if (passwordDto.getPassword().equals(passwordDto.getRePassword())
                && encoder.matches(passwordDto.getPassword(), user.getPassword())) {
            userRepository.delete(user);
            log.info("User deleted. Username: {} ", user.getUsername());
            mongoTemplate.detelePostOfUser(userId);
            log.info("User's posts were successfully deleted");
        } else {
            throw new InvalidPasswordException("yanlis sifre");
        }
    }   // test ok

    public void changePassword(Long userId, ChangePasswordDto passwordDto) {
        log.info("changePassword method started by user id: {}", userId);
        if (!passwordDto.getPassword().equals(passwordDto.getRePassword()))
            throw new InvalidPasswordException("sifreler eyni deyil");
        User user = userRepository.findById(userId).orElseThrow(() -> new NotFoundException("user tapilmadi"));
        if (!encoder.matches(passwordDto.getOldPassword(), user.getPassword()))
            throw new InvalidPasswordException("yanlis sifre");
        user.setPassword(encoder.encode(passwordDto.getPassword()));
        userRepository.save(user);
        log.debug("password changed. Username: {}", user.getUsername());
    }  // test ok


    public TokenPairDto changeUsername(Long userId, ChangeUsernameDto changeUsernameDto) {
        log.info("changeUsername method started by user id: {}", userId);
        User user = userRepository.findById(userId).orElseThrow(() -> new NotFoundException("user tapilmadi"));
        if (!encoder.matches(changeUsernameDto.getPassword(), user.getPassword()))
            throw new InvalidPasswordException("yanlis sifre");
        if (userRepository.existsByUsername(changeUsernameDto.getNewUsername()))
            throw new UsernameAlreadyExistsException("username artiq islenir");
        user.setUsername(changeUsernameDto.getNewUsername());
        mongoTemplate.updateUsername(userId, user.getUsername());
        userRepository.save(user);
        log.debug("username changed. New username: {}", user.getUsername());

        LoginDto loginDto = new LoginDto();
        loginDto.setUsername(changeUsernameDto.getNewUsername());
        loginDto.setPassword(changeUsernameDto.getPassword());
        return login(loginDto);


    }  //test ok

    public void changeEmail(Long userId, ChangeEmailRequest changeEmailRequest) {
        log.info("changeUsername method started by user id: {}", userId);

        String password = userRepository.getPassword(userId);
        if (!encoder.matches(changeEmailRequest.getPassword(), password))
            throw new InvalidPasswordException("wrong password");
        if (userRepository.existsByEmail(changeEmailRequest.getEmail()))
            throw new AlreadyExistsException("email already used");

        emailService.sendOtpForChangeEmail(changeEmailRequest.getEmail());
        log.info("send otp code for change email. User id: {}", userId);

    } // test ok

    public void logout() {
        log.info("logout method started");

        MyUserDetails myUserDetails =
                (MyUserDetails) SecurityContextHolder
                        .getContext()
                        .getAuthentication()
                        .getPrincipal();

        User user = myUserDetails.getUser();

        jwtUtil.deleteRefleshTokenByUser(user.getUsername());
        log.info("username: {} logouted", user.getUsername());

    } //test ok

    public void makeAdmin(Long userId) {
        log.info("makeAdmin method started");

        User user = userRepository.findById(userId).orElseThrow(() -> new NotFoundException("user tapilmadi"));
        user.setRole(Role.ADMIN);
        userRepository.save(user);

        log.info("username: {} is admin", user.getUsername());
    }
}

