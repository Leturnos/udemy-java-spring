package com.udemy.spring_boot.services;

import com.udemy.spring_boot.data.dto.security.AccountCredentialsDTO;
import com.udemy.spring_boot.data.dto.security.TokenDTO;
import com.udemy.spring_boot.exception.RequiredObjectIsNullException;
import com.udemy.spring_boot.model.User;
import com.udemy.spring_boot.repository.UserRepository;
import com.udemy.spring_boot.security.jwt.JwtTokenProvider;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class AuthService {

    private final Logger logger = LoggerFactory.getLogger(AuthService.class);

    private final AuthenticationManager authenticationManager;

    private final JwtTokenProvider jwtTokenProvider;

    private final UserRepository userRepository;

    private final PasswordEncoder passwordEncoder;

    public AuthService(
            AuthenticationManager authenticationManager,
            JwtTokenProvider jwtTokenProvider,
            UserRepository userRepository,
            PasswordEncoder passwordEncoder) {
        this.authenticationManager = authenticationManager;
        this.jwtTokenProvider = jwtTokenProvider;
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    public ResponseEntity<TokenDTO> signIn(AccountCredentialsDTO credentialsDTO) {
        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(
                        credentialsDTO.username(),
                        credentialsDTO.password()
                )
        );
        var user = userRepository.findByUsername(credentialsDTO.username());
        if (user == null) throw new UsernameNotFoundException("Username " + credentialsDTO.username() + " not found");
        var tokenResponse = jwtTokenProvider.createAccessToken(
                credentialsDTO.username(),
                user.getRoles()
        );
        return ResponseEntity.ok(tokenResponse);
    }

    public ResponseEntity<TokenDTO> refreshToken(String username, String refreshToken) {
        var user = userRepository.findByUsername(username);
        TokenDTO token;
        if (user != null) {
            token = jwtTokenProvider.createRefreshToken(refreshToken);
        } else {
            throw new UsernameNotFoundException("Username " + username + " not found");
        }
        return ResponseEntity.ok(token);
    }

    // Apenas para estudo
    public AccountCredentialsDTO create(AccountCredentialsDTO user) {
        if (user == null) throw new RequiredObjectIsNullException();

        logger.info("Creating one new User");

        var entity = new User();
        entity.setFullName(user.fullname());
        entity.setUserName(user.username());
        entity.setPassword(passwordEncoder.encode(user.password()));
        entity.setAccountNonExpired(true);
        entity.setAccountNonLocked(true);
        entity.setCredentialsNonExpired(true);
        entity.setEnabled(true);

        var dto = userRepository.save(entity);
        return new AccountCredentialsDTO(dto.getUsername(), dto.getPassword(), dto.getFullName());
    }
}
