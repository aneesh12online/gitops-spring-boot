package dev.parcel.api;

import java.util.Map;

import org.springframework.boot.info.BuildProperties;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

/** Answers the question GitOps users ask most: what is running right now? */
@RestController
class VersionController {

    private final BuildProperties build;
    private final ParcelProperties properties;

    VersionController(BuildProperties build, ParcelProperties properties) {
        this.build = build;
        this.properties = properties;
    }

    @GetMapping("/api/version")
    Map<String, String> version() {
        return Map.of("service", build.getArtifact(),
                "version", build.getVersion(),
                "banner", properties.banner());
    }
}
