package dev.vlaship.backoffice.client;

import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatusCode;

import java.net.URI;

@Getter
@RequiredArgsConstructor
public class ClientException extends RuntimeException {
    private final URI url;
    private final HttpMethod method;
    private final HttpStatusCode status;
    private final String body;
}
