package dev.parcel.api;

import java.time.Instant;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;

@Entity
public class Parcel {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @jakarta.persistence.Column(name = "recipient_name")
    private String recipient;
    private String destination;
    private String status;
    private Instant createdAt;
    private Integer weightGrams;

    protected Parcel() {
    }

    Parcel(String recipient, String destination) {
        this.recipient = recipient;
        this.destination = destination;
        this.status = "CREATED";
        this.createdAt = Instant.now();
    }

    public Long getId() {
        return id;
    }

    public String getRecipient() {
        return recipient;
    }

    public String getDestination() {
        return destination;
    }

    public String getStatus() {
        return status;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public Integer getWeightGrams() {
        return weightGrams;
    }
}
