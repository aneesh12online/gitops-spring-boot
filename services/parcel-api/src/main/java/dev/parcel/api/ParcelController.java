package dev.parcel.api;

import java.net.URI;
import java.util.List;
import java.util.concurrent.ThreadLocalRandom;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/api/parcels")
class ParcelController {

    record NewParcel(@NotBlank String recipient, @NotBlank String destination) {
    }

    private final ParcelRepository parcels;
    private final NotifyClient notify;
    private final ParcelProperties properties;

    ParcelController(ParcelRepository parcels, NotifyClient notify, ParcelProperties properties) {
        this.parcels = parcels;
        this.notify = notify;
        this.properties = properties;
    }

    @PostMapping
    ResponseEntity<Parcel> create(@Valid @RequestBody NewParcel request) {
        Parcel saved = parcels.save(new Parcel(request.recipient(), request.destination()));
        notify.parcelCreated(saved);
        return ResponseEntity.created(URI.create("/api/parcels/" + saved.getId())).body(saved);
    }

    @GetMapping
    List<Parcel> list() {
        failSometimes();
        return parcels.findAll();
    }

    @GetMapping("/{id}")
    Parcel get(@PathVariable long id) {
        return parcels.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
    }

    private void failSometimes() {
        if (ThreadLocalRandom.current().nextDouble() < properties.faults().errorRate()) {
            throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "Injected fault");
        }
    }
}
