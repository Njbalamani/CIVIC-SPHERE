package com.civicsphere.api.controller;

import com.civicsphere.common.exception.ApiException;
import com.civicsphere.domain.Notification;
import com.civicsphere.repository.NotificationRepository;
import com.civicsphere.security.UserPrincipal;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.time.Instant;
import java.util.List;

@RestController
@RequestMapping("/api/v1/notifications")
@RequiredArgsConstructor
public class NotificationController {
    private final NotificationRepository repository;

    @GetMapping
    public List<Notification> mine(Authentication auth) {
        if (auth.getPrincipal() instanceof UserPrincipal principal && principal.getCitizenId() != null) {
            return repository.findByCitizenIdOrderByCreatedAtDesc(principal.getCitizenId());
        }
        return repository.findByUserIdOrderByCreatedAtDesc(principalId(auth));
    }

    @PostMapping("/{id}/read")
    public Notification markRead(@PathVariable Long id, Authentication auth) {
        Notification notification = repository.findById(id).orElseThrow(() -> ApiException.notFound("Notification not found"));
        boolean ownedByUser = notification.getUser() != null && notification.getUser().getId().equals(principalId(auth));
        boolean ownedByCitizen = notification.getCitizen() != null && notification.getCitizen().getId().equals(citizenId(auth));
        if (!ownedByUser && !ownedByCitizen) {
            throw new ApiException(HttpStatus.FORBIDDEN, "Notification does not belong to viewer");
        }
        notification.setReadAt(Instant.now());
        return repository.save(notification);
    }

    private Long principalId(Authentication auth) {
        if (auth.getPrincipal() instanceof UserPrincipal principal) return principal.getId();
        throw new ApiException(HttpStatus.FORBIDDEN, "Authentication required");
    }

    private Long citizenId(Authentication auth) {
        if (auth.getPrincipal() instanceof UserPrincipal principal && principal.getCitizenId() != null) return principal.getCitizenId();
        return -1L;
    }
}
