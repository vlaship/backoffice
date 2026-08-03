package dev.vlaship.backoffice.service;

import dev.vlaship.backoffice.exception.BadRequestException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import io.micrometer.observation.annotation.Observed;
import dev.vlaship.backoffice.domain.User;
import dev.vlaship.backoffice.repository.UserRepository;

@Slf4j
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
@Observed(name = "auth.service")
public class UserService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;
    private final TokenService tokenService;

    public String login(User user) {
        var auth = authenticationManager.authenticate(new UsernamePasswordAuthenticationToken(user.getName(), user.getPassword()));
        var jwt = tokenService.generateToken(auth.getName());
        return jwt.getTokenValue();
    }

    @Transactional
    public void signup(User user) {
        if (userRepository.findByName(user.getName()).isPresent()) {
            throw new BadRequestException("Username '" + user.getName() + "' already exists");
        }
        var encoded = passwordEncoder.encode(user.getPassword());
        user.setPassword(encoded);
        userRepository.save(user);
    }
}
