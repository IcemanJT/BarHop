package com.barhop.backend.auth;

import com.barhop.backend.user.*;
import com.google.api.client.googleapis.auth.oauth2.GoogleIdToken;
import com.google.api.client.googleapis.auth.oauth2.GoogleIdTokenVerifier;
import com.google.api.client.http.javanet.NetHttpTransport;
import com.google.api.client.json.gson.GsonFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.Collections;

@Service
public class AuthService {

    private final UserRepository userRepository;
    private final JwtService jwtService;
    private final String googleClientId;

    public AuthService(
            UserRepository userRepository,
            JwtService jwtService,
            @Value("${app.google.client-id:${GOOGLE_CLIENT_ID:}}") String googleClientId
    ) {
        this.userRepository = userRepository;
        this.jwtService = jwtService;
        this.googleClientId = googleClientId;
    }

    public AuthResponse loginWithGoogle(GoogleLoginRequest request) {
        if (googleClientId == null || googleClientId.isBlank()) {
            throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE, "Google auth is not configured");
        }

        GoogleIdToken.Payload payload = verifyGoogleCredential(request.credential());
        String googleSub = payload.getSubject();
        String email = normalizeEmail(payload.getEmail());
        String displayName = resolveDisplayName(payload, email);

        User user = userRepository.findByGoogleSub(googleSub)
                .or(() -> userRepository.findByEmailIgnoreCase(email))
                .map(existingUser -> {
                    if (existingUser.getDisplayName() == null || existingUser.getDisplayName().isBlank()) {
                        existingUser.setDisplayName(displayName);
                    }
                    if (existingUser.getGoogleSub() == null) {
                        existingUser.setGoogleSub(googleSub);
                    }
                    existingUser.setAuthProvider(AuthProvider.GOOGLE);
                    return existingUser;
                })
                .orElseGet(() -> new User(
                        email,
                        null,
                        displayName,
                        UserRole.USER,
                        AuthProvider.GOOGLE,
                        googleSub
                ));

        return toAuthResponse(userRepository.save(user));
    }

    private GoogleIdToken.Payload verifyGoogleCredential(String credential) {
        try {
            GoogleIdTokenVerifier verifier = new GoogleIdTokenVerifier.Builder(new NetHttpTransport(), GsonFactory.getDefaultInstance())
                    .setAudience(Collections.singletonList(googleClientId))
                    .build();
            GoogleIdToken idToken = verifier.verify(credential);

            if (idToken == null) {
                throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Invalid Google credential");
            }

            GoogleIdToken.Payload payload = idToken.getPayload();
            if (!Boolean.TRUE.equals(payload.getEmailVerified())) {
                throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Google email is not verified");
            }
            return payload;
        } catch (ResponseStatusException ex) {
            throw ex;
        } catch (Exception ex) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Invalid Google credential");
        }
    }

    private AuthResponse toAuthResponse(User user) {
        return new AuthResponse(jwtService.generateToken(user), UserDto.from(user));
    }

    private String normalizeEmail(String email) {
        return email.trim().toLowerCase();
    }

    private String resolveDisplayName(GoogleIdToken.Payload payload, String email) {
        Object name = payload.get("name");
        if (name instanceof String stringName && !stringName.isBlank()) {
            return stringName;
        }
        return email.substring(0, email.indexOf("@"));
    }
}
