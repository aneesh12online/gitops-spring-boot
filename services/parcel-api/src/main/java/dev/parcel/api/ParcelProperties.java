package dev.parcel.api;

import java.net.URI;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties("parcel")
public record ParcelProperties(String banner, URI notifyUrl, Faults faults) {

    /** Lets a release be made deliberately bad, so that rollbacks can be practised. */
    public record Faults(double errorRate) {
    }
}
