package com.example.bookstore;

import com.example.bookstore.Dtos.TokenResponse;
import com.example.bookstore.Entities.AppUser;
import com.example.bookstore.Entities.Role;
import com.example.bookstore.Repositories.UserRepository;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.JwsHeader;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.time.Instant;
import java.time.temporal.ChronoUnit;

@Service
public class AuthService {

    private static final long TOKEN_TTL_SECONDS = 3600;

    private final UserRepository users;
    private final PasswordEncoder encoder;
    private final JwtEncoder jwtEncoder;

    public AuthService(UserRepository users, PasswordEncoder encoder, JwtEncoder jwtEncoder) {
        this.users = users;
        this.encoder = encoder;
        this.jwtEncoder = jwtEncoder;
    }

    /** Registers a regular USER (self-service sign-up can never create an ADMIN). */
    public TokenResponse register(String email, String password) {
        String normalized = email.trim().toLowerCase();
        if (users.findByEmail(normalized).isPresent()) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Email already registered");
        }
        AppUser user = new AppUser();
        user.email = normalized;
        user.passwordHash = encoder.encode(password);
        user.role = Role.USER;
        return issueToken(users.save(user));
    }

    public TokenResponse login(String email, String password) {
        AppUser user = users.findByEmail(email.trim().toLowerCase())
                .filter(u -> encoder.matches(password, u.passwordHash))
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Invalid credentials"));
        return issueToken(user);
    }

    private TokenResponse issueToken(AppUser user) {
        Instant now = Instant.now();
        JwtClaimsSet claims = JwtClaimsSet.builder()
                .subject(String.valueOf(user.id)) // the authenticated user id
                .claim("email", user.email)
                .claim("role", user.role.name())
                .issuedAt(now)
                .expiresAt(now.plus(TOKEN_TTL_SECONDS, ChronoUnit.SECONDS))
                .build();
        String token = jwtEncoder.encode(
                JwtEncoderParameters.from(JwsHeader.with(MacAlgorithm.HS256).build(), claims)).getTokenValue();
        return new TokenResponse(token, "Bearer", TOKEN_TTL_SECONDS, user.id, user.email, user.role);
    }
}
