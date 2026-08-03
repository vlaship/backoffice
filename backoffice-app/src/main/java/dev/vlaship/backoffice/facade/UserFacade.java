package dev.vlaship.backoffice.facade;

import io.micrometer.core.annotation.Timed;
import io.micrometer.observation.annotation.Observed;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import dev.vlaship.backoffice.dto.LoginRequest;
import dev.vlaship.backoffice.dto.LoginResponse;
import dev.vlaship.backoffice.dto.SignupRequest;
import dev.vlaship.backoffice.mapper.UserMapper;
import dev.vlaship.backoffice.metrics.BusinessMetrics;
import dev.vlaship.backoffice.service.UserService;

@Slf4j
@Service
@RequiredArgsConstructor
@Timed("backoffice.facade")
@Observed(name = "auth.facade")
public class UserFacade {

    private final UserService userService;
    private final UserMapper userMapper;
    private final BusinessMetrics metrics;

    public LoginResponse login(LoginRequest req) {
        var token = userService.login(userMapper.convert(req));
        metrics.authLogin();
        return userMapper.convert(token);
    }

    public void signup(SignupRequest request) {
        userService.signup(userMapper.convert(request));
        metrics.authSignup();
    }
}
