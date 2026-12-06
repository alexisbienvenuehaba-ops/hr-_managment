package com.example.rh_managment.service.serviceImpl;

import com.example.rh_managment.dto.request.LoginRequestDto;
import com.example.rh_managment.dto.response.LoginResponseDto;
import com.example.rh_managment.entity.UserEntity;
import com.example.rh_managment.repository.UserRepository;
import com.example.rh_managment.repository.UserRoleRepository;
import com.example.rh_managment.service.AuthService;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.JwsHeader;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.Instant;
import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class AuthServiceImpl implements AuthService {

    private final UserRepository userRepository;
    private final UserRoleRepository userRoleRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtEncoder jwtEncoder;

    @Value("${app.jwt.expiration-minutes}")
    private long expirationMinutes;

    @Override
    public LoginResponseDto login(LoginRequestDto dto) {
        // 1. Retrouver l'utilisateur
        UserEntity user = userRepository
                .findByUsernameUserIgnoreCase(dto.getUsername().trim())
                .orElseThrow(this::invalidCredentials);

        // 2. Verifier le mot de passe (compare avec la version chiffree)
        if (!passwordEncoder.matches(dto.getPassword(), user.getPasswordHashUser())) {
            throw invalidCredentials();
        }

        // 3. Verifier que le compte est actif
        if (!Boolean.TRUE.equals(user.getActiveUser())) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Account is disabled");
        }

        // 4. Recuperer les roles de l'utilisateur
        List<String> roles = userRoleRepository.findByUser_IdUser(user.getIdUser())
                .stream()
                .map(link -> link.getRole().getNameRole())
                .toList();

        // 5. Fabriquer le jeton
        Instant now = Instant.now();
        JwtClaimsSet claims = JwtClaimsSet.builder()
                .subject(user.getUsernameUser())
                .issuedAt(now)
                .expiresAt(now.plusSeconds(expirationMinutes * 60))
                .claim("roles", roles)
                .build();
        JwsHeader header = JwsHeader.with(MacAlgorithm.HS256).build();
        String token = jwtEncoder.encode(JwtEncoderParameters.from(header, claims)).getTokenValue();

        // 6. Preparer la reponse
        LoginResponseDto response = new LoginResponseDto();
        response.setAccessToken(token);
        response.setTokenType("Bearer");
        response.setExpiresInMinutes(expirationMinutes);
        response.setUsername(user.getUsernameUser());
        response.setRoles(roles);
        return response;
    }

    // Meme message pour "identifiant inconnu" et "mauvais mot de passe"
    private ResponseStatusException invalidCredentials() {
        return new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Invalid username or password");
    }
}