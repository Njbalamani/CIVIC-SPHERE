package com.civicsphere.service;

import com.civicsphere.common.exception.ApiException;
import com.civicsphere.domain.Notification;
import com.civicsphere.repository.CitizenRepository;
import com.civicsphere.repository.NotificationRepository;
import com.civicsphere.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class NotificationService {
    private final NotificationRepository notificationRepository;
    private final UserRepository userRepository;
    private final CitizenRepository citizenRepository;

    public Notification createForUser(Long userId, String title, String message, String channel) {
        Notification n = new Notification();
        n.setUser(userRepository.findById(userId).orElseThrow(() -> ApiException.notFound("User not found")));
        n.setTitle(title);
        n.setMessage(message);
        n.setChannel(channel == null ? "IN_APP" : channel);
        n.setStatus("SENT");
        return notificationRepository.save(n);
    }

    public Notification createForCitizen(Long citizenId, String title, String message, String channel) {
        Notification n = new Notification();
        n.setCitizen(citizenRepository.findById(citizenId).orElseThrow(() -> ApiException.notFound("Citizen not found")));
        n.setTitle(title);
        n.setMessage(message);
        n.setChannel(channel == null ? "IN_APP" : channel);
        n.setStatus("SENT");
        return notificationRepository.save(n);
    }
}
