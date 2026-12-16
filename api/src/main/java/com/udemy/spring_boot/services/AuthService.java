package com.udemy.spring_boot.services;

import com.udemy.spring_boot.data.dto.security.AccountCredentialsDTO;
import com.udemy.spring_boot.data.dto.security.TokenDTO;
import com.udemy.spring_boot.repository.UserRepository;
import com.udemy.spring_boot.security.jwt.JwtTokenProvider;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

@Service
public class AuthService {

    private final AuthenticationManager authenticationManager;

    private final JwtTokenProvider jwtTokenProvider;

    private final UserRepository userRepository;

    public AuthService(AuthenticationManager authenticationManager, JwtTokenProvider jwtTokenProvider, UserRepository userRepository) {
        this.authenticationManager = authenticationManager;
        this.jwtTokenProvider = jwtTokenProvider;
        this.userRepository = userRepository;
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
}
