package dev.parcel.notify;

import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

/** Pretends to send e-mail: it logs the message and remembers it in memory. */
@RestController
class NotificationController {

    record Notification(long parcelId, String recipient) {
    }

    private static final Logger log = LoggerFactory.getLogger(NotificationController.class);

    private final List<Notification> sent = new CopyOnWriteArrayList<>();
    private final String sender;

    NotificationController(@Value("${notify.sender}") String sender) {
        this.sender = sender;
    }

    @PostMapping("/api/notifications")
    @ResponseStatus(HttpStatus.ACCEPTED)
    void send(@RequestBody Notification notification) {
        log.info("Mail from {} to {} about parcel {}", sender,
                notification.recipient(), notification.parcelId());
        sent.add(notification);
    }

    @GetMapping("/api/notifications")
    List<Notification> sent() {
        return sent;
    }
}
