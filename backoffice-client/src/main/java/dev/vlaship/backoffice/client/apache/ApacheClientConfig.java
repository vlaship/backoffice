package dev.vlaship.backoffice.client.apache;

import dev.vlaship.backoffice.client.ClientException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.hc.client5.http.HttpRequestRetryStrategy;
import org.apache.hc.client5.http.config.ConnectionConfig;
import org.apache.hc.client5.http.config.RequestConfig;
import org.apache.hc.client5.http.impl.DefaultHttpRequestRetryStrategy;
import org.apache.hc.client5.http.impl.classic.HttpClientBuilder;
import org.apache.hc.client5.http.impl.io.PoolingHttpClientConnectionManager;
import org.apache.hc.client5.http.impl.LaxRedirectStrategy;
import org.apache.hc.core5.http.HttpRequest;
import org.apache.hc.core5.util.TimeValue;
import org.apache.hc.core5.util.Timeout;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.client.ClientHttpRequestFactory;
import org.springframework.http.client.HttpComponentsClientHttpRequestFactory;
import org.springframework.web.client.RestClient;

@Slf4j
@Configuration
@RequiredArgsConstructor
@EnableConfigurationProperties(ApacheClientProperties.class)
public class ApacheClientConfig {

    @Bean
    public PoolingHttpClientConnectionManager poolingHttpClientConnectionManager(ApacheClientProperties props) {
        var connectionManager = new PoolingHttpClientConnectionManager();
        var connectionConfig = ConnectionConfig.custom()
                .setConnectTimeout(Timeout.of(props.connectionTimeout()))
                .setSocketTimeout(Timeout.of(props.socketTimeout()))
                .build();
        connectionManager.setDefaultConnectionConfig(connectionConfig);
        connectionManager.setMaxTotal(props.pooling().maxTotal());
        connectionManager.setDefaultMaxPerRoute(props.pooling().defaultMaxPerRoute());
        return connectionManager;
    }

    @Bean
    public HttpRequestRetryStrategy httpRequestRetryStrategy(ApacheClientProperties props) {
        return new DefaultHttpRequestRetryStrategy(
                props.retry().count(),
                TimeValue.ofMilliseconds(props.retry().interval())
        ) {
            @Override
            protected boolean handleAsIdempotent(HttpRequest request) {
                return true;
            }
        };
    }

    @Bean
    public ClientHttpRequestFactory clientHttpRequestFactory(
            PoolingHttpClientConnectionManager connectionManager,
            HttpRequestRetryStrategy retryStrategy,
            ApacheClientProperties props
    ) {
        var requestConfig = RequestConfig.custom()
                .setResponseTimeout(Timeout.of(props.responseTimeout()))
                .build();

        var client = HttpClientBuilder.create()
                .setConnectionManager(connectionManager)
                .setRetryStrategy(retryStrategy)
                .setRedirectStrategy(new LaxRedirectStrategy())
                .setDefaultRequestConfig(requestConfig)
                .build();

        return new HttpComponentsClientHttpRequestFactory(client);
    }

    @Bean
    public RestClient clientRestClient(ClientHttpRequestFactory clientHttpRequestFactory) {
        return RestClient.builder()
                .defaultStatusHandler(HttpStatusCode::isError, (request, response) -> {
                    var status = response.getStatusCode();
                    var body = new String(response.getBody().readAllBytes());
                    log.error("Error: {} {} {} {}", request.getURI(), request.getMethod(), status, body);
                    throw new ClientException(request.getURI(), request.getMethod(), status, body);
                })
                .requestFactory(clientHttpRequestFactory)
                .build();
    }
}
