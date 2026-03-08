package com.routeoptimizer.model;

import javax.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import java.time.LocalDateTime;
import java.util.List;

@Entity
@Table(name = "supply_routes")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class SupplyRoute {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String name;

    @Column(nullable = false)
    private String origin;

    @Column(nullable = false)
    private String destination;

    @Column(name = "origin_lat")
    private Double originLat;

    @Column(name = "origin_lng")
    private Double originLng;

    @Column(name = "dest_lat")
    private Double destLat;

    @Column(name = "dest_lng")
    private Double destLng;

    // JSON string of waypoints [[lat,lng], ...]
    @Column(columnDefinition = "TEXT")
    private String waypointsJson;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private RouteStatus status;

    @Column(name = "risk_score")
    private Integer riskScore;

    private String distance;

    @Column(name = "estimated_time")
    private String estimatedTime;

    @Column(name = "transport_mode")
    private String transportMode;

    // Comma-separated conflict zone names this route avoids
    @Column(name = "avoids_zones", columnDefinition = "TEXT")
    private String avoidsZones;

    @Column(name = "is_active")
    private Boolean isActive = true;

    @Column(name = "created_at")
    private LocalDateTime createdAt = LocalDateTime.now();

    @Column(name = "updated_at")
    private LocalDateTime updatedAt = LocalDateTime.now();

    @PreUpdate
    void onUpdate() { this.updatedAt = LocalDateTime.now(); }

    public enum RouteStatus {
        safe, caution, blocked
    }
}
