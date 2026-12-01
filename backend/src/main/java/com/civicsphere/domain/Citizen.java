package com.civicsphere.domain;

import com.civicsphere.common.BaseEntity;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

@Getter @Setter
@Entity
@Table(name = "citizens")
public class Citizen extends BaseEntity {
    @Column(nullable = false, unique = true, length = 40)
    private String citizenNumber;
    @Column(name = "first_name", nullable = false, length = 100)
    private String firstName;
    @Column(name = "last_name", nullable = false, length = 100)
    private String lastName;
    @Column(nullable = false, unique = true, length = 200)
    private String email;
    @Column(length = 40)
    private String phone;
    @Column(name = "address_line1", length = 250)
    private String addressLine1;
    @Column(name = "address_line2", length = 250)
    private String addressLine2;
    @Column(length = 100)
    private String city;
    @Column(name = "postal_code", length = 20)
    private String postalCode;
    private Double latitude;
    private Double longitude;
    @Column(name = "notification_preferences", length = 500)
    private String notificationPreferences;
    @Column(nullable = false)
    private boolean active = true;
}
