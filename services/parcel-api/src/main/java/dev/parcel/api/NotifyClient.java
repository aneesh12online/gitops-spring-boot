package dev.parcel.api;

import java.time.Duration;
import java.util.Map;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

/** Tells notify-service about a new parcel. A failure is logged, never passed on. */
@Component
class NotifyClient {

    private static final Logger log = LoggerFactory.getLogger(NotifyClient.class);

    private final RestClient client;

    NotifyClient(RestClient.Builder builder, ParcelProperties properties) {
        var factory = new SimpleClientHttpRequestFactory();
        factory.setConnectTimeout(Duration.ofSeconds(1));
        factory.setReadTimeout(Duration.ofSeconds(2));
        this.client = builder.requestFactory(factory)
                .baseUrl(properties.notifyUrl())
                .build();
    }

    void parcelCreated(Parcel parcel) {
        try {
            client.post().uri("/api/notifications")
                    .body(Map.of("parcelId", parcel.getId(), "recipient", parcel.getRecipient()))
                    .retrieve()
                    .toBodilessEntity();
        }
        catch (RestClientException ex) {
            log.warn("Could not notify about parcel {}: {}", parcel.getId(), ex.getMessage());
        }
    }
}
