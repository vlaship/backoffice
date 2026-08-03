package dev.vlaship.backoffice.controller;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.RestController;
import dev.vlaship.backoffice.api.AuthApi;
import dev.vlaship.backoffice.dto.LoginRequest;
import dev.vlaship.backoffice.dto.LoginResponse;
import dev.vlaship.backoffice.dto.SignupRequest;
import dev.vlaship.backoffice.facade.UserFacade;

@Slf4j
@RestController
@RequiredArgsConstructor
public class AuthController implements AuthApi {

    private final UserFacade userFacade;

    @Override
    public void signup(SignupRequest request) {
        userFacade.signup(request);
    }

    @Override
    public LoginResponse login(LoginRequest request) {
        return userFacade.login(request);
    }
}
