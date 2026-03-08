package com.routeoptimizer.service;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.routeoptimizer.dto.RouteDto;
import com.routeoptimizer.model.ConflictZone;
import com.routeoptimizer.model.SupplyRoute;
import com.routeoptimizer.repository.ConflictZoneRepository;
import com.routeoptimizer.repository.SupplyRouteRepository;
import org.springframework.stereotype.Service;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class RouteService {

    private final SupplyRouteRepository routeRepository;
    private final ConflictZoneRepository conflictZoneRepository;
    private final ObjectMapper objectMapper = new ObjectMapper();

    public RouteService(SupplyRouteRepository routeRepository,
                        ConflictZoneRepository conflictZoneRepository) {
        this.routeRepository = routeRepository;
        this.conflictZoneRepository = conflictZoneRepository;
    }

    public List<RouteDto.RouteResponse> getAllRoutes() {
        return routeRepository.findAllOrderByRiskAsc().stream()
                .map(this::toDto)
                .collect(Collectors.toList());
    }

    public List<RouteDto.RouteResponse> getSafeRoutes(int maxRisk) {
        return routeRepository.findSafeRoutes(maxRisk).stream()
                .map(this::toDto)
                .collect(Collectors.toList());
    }

    public List<RouteDto.ConflictZoneResponse> getAllConflictZones() {
        return conflictZoneRepository.findByIsActiveTrue().stream()
                .map(this::toZoneDto)
                .collect(Collectors.toList());
    }

    private RouteDto.RouteResponse toDto(SupplyRoute r) {
        List<double[]> waypoints;
        try {
            waypoints = objectMapper.readValue(r.getWaypointsJson(), new TypeReference<List<double[]>>() {});
        } catch (Exception e) {
            waypoints = Collections.emptyList();
        }

        List<String> avoids = r.getAvoidsZones() != null
                ? Arrays.asList(r.getAvoidsZones().split(","))
                : Collections.emptyList();

        return RouteDto.RouteResponse.builder()
                .id(r.getId())
                .name(r.getName())
                .origin(r.getOrigin())
                .destination(r.getDestination())
                .originCoords(new double[]{r.getOriginLat(), r.getOriginLng()})
                .destCoords(new double[]{r.getDestLat(), r.getDestLng()})
                .waypoints(waypoints)
                .status(r.getStatus().name())
                .riskScore(r.getRiskScore())
                .distance(r.getDistance())
                .estimatedTime(r.getEstimatedTime())
                .mode(r.getTransportMode())
                .avoids(avoids)
                .build();
    }

    private RouteDto.ConflictZoneResponse toZoneDto(ConflictZone z) {
        return RouteDto.ConflictZoneResponse.builder()
                .id(z.getId())
                .name(z.getName())
                .lat(z.getLatitude())
                .lng(z.getLongitude())
                .severity(z.getSeverity().name())
                .radius(z.getRadiusKm())
                .build();
    }
}
