package com.civicsphere.domain;

import com.civicsphere.common.BaseEntity;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

@Getter @Setter
@Entity
@Table(name = "response_teams")
public class ResponseTeam extends BaseEntity {
    @Column(name = "team_code", nullable = false, unique = true, length = 60)
    private String teamCode;
    @Column(nullable = false, length = 200)
    private String name;
    @Column(name = "team_type", nullable = false, length = 80)
    private String teamType;
    @Column(name = "leader_name", length = 150)
    private String leaderName;
    @Column(name = "contact_phone", length = 40)
    private String contactPhone;
    @Column(nullable = false)
    private boolean active = true;
}
