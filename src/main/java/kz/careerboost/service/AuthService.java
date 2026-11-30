
package kz.careerboost.service;

import kz.careerboost.dto.AuthResponse;
import kz.careerboost.dto.LoginRequest;
import kz.careerboost.dto.RegisterRequest;
import kz.careerboost.model.AppUser;
import kz.careerboost.model.Role;
import kz.careerboost.repository.UserRepository;
import kz.careerboost.security.JwtService;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class AuthService {

    private final UserRepository users;
    private final PasswordEncoder encoder;
    private final JwtService jwt;

    public AuthService(
            UserRepository users,
            PasswordEncoder encoder,
            JwtService jwt
    ) {
        this.users = users;
        this.encoder = encoder;
        this.jwt = jwt;
    }

    public AuthResponse register(RegisterRequest request) {

        if (users.existsByEmail(request.email())) {
            throw new IllegalArgumentException(
                    "Email already registered"
            );
        }

        Role role = request.role() == null
                ? Role.CANDIDATE
                : request.role();

        AppUser user = users.save(
                new AppUser(
                        request.email(),
                        encoder.encode(request.password()),
                        role
                )
        );

        return new AuthResponse(
                jwt.generate(user.getEmail()),
                user.getEmail(),
                user.getRole().name()
        );
    }

    public AuthResponse login(LoginRequest request) {

        AppUser user = users.findByEmail(request.email())
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "Invalid credentials"
                        )
                );

        if (!encoder.matches(
                request.password(),
                user.getPassword()
        )) {
            throw new IllegalArgumentException(
                    "Invalid credentials"
            );
        }

        return new AuthResponse(
                jwt.generate(user.getEmail()),
                user.getEmail(),
                user.getRole().name()
        );
    }
}

