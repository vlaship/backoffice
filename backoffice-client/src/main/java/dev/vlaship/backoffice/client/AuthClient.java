package dev.vlaship.backoffice.client;

import dev.vlaship.backoffice.api.AuthApi;
import dev.vlaship.backoffice.dto.LoginRequest;
import dev.vlaship.backoffice.dto.LoginResponse;
import dev.vlaship.backoffice.dto.SignupRequest;
import org.jspecify.annotations.Nullable;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.util.UriComponentsBuilder;

@Component
public class AuthClient implements AuthApi {

    private final RestClient restClient;

    public AuthClient(
            ClientProperties clientProperties,
            @Qualifier("clientRestClient") RestClient restClient
    ) {
        var baseUrl = UriComponentsBuilder.fromUriString(clientProperties.baseUrl())
                .path(clientProperties.path())
                .toUriString();
        this.restClient = restClient.mutate().baseUrl(baseUrl).build();
    }

    @Override
    public void signup(SignupRequest request) {
        restClient.post()
                .uri("/signup")
                .body(request)
                .retrieve()
                .toBodilessEntity();
    }

    @Override
    public @Nullable LoginResponse login(LoginRequest request) {
        return restClient.post()
                .uri("/login")
                .body(request)
                .retrieve()
                .toEntity(LoginResponse.class)
                .getBody();
    }
}
