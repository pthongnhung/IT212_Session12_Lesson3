package com.example.ss12_ss03.entity;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "audit_logs")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AuditLog {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "operator", length = 50, nullable = false)
    private String operator;

    @Column(name = "role", length = 20)
    private String role;

    @Column(name = "action", length = 100, nullable = false)
    private String action;

    @Column(name = "target_session_id", length = 50)
    private String targetSessionId;

    @Column(name = "details", length = 500)
    private String details;

    @Column(name = "ip_address", length = 50)
    private String ipAddress;

    @Column(name = "timestamp")
    private LocalDateTime timestamp;

    @PrePersist
    protected void onCreate() {
        timestamp = LocalDateTime.now();
    }
}
