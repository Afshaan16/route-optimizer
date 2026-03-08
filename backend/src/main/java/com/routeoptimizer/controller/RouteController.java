package com.routeoptimizer.controller;

import com.routeoptimizer.dto.RouteDto;
import com.routeoptimizer.service.RouteService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/v1")
@CrossOrigin(origins = "*")
public class RouteController {

    private final RouteService routeService;

    public RouteController(RouteService routeService) {
        this.routeService = routeService;
    }

    /**
     * GET /api/v1/routes
     * Returns all active supply routes ordered by risk (safest first)
     */
    @GetMapping("/routes")
    public ResponseEntity<List<RouteDto.RouteResponse>> getAllRoutes() {
        return ResponseEntity.ok(routeService.getAllRoutes());
    }

    /**
     * GET /api/v1/routes/safe?maxRisk=30
     * Returns routes below the given risk threshold
     */
    @GetMapping("/routes/safe")
    public ResponseEntity<List<RouteDto.RouteResponse>> getSafeRoutes(
            @RequestParam(defaultValue = "30") int maxRisk) {
        return ResponseEntity.ok(routeService.getSafeRoutes(maxRisk));
    }

    /**
     * GET /api/v1/conflict-zones
     * Returns all active conflict zones
     */
    @GetMapping("/conflict-zones")
    public ResponseEntity<List<RouteDto.ConflictZoneResponse>> getConflictZones() {
        return ResponseEntity.ok(routeService.getAllConflictZones());
    }

    /**
     * GET /api/v1/health
     * Health check endpoint
     */
    @GetMapping("/health")
    public ResponseEntity<Map<String, String>> health() {
        return ResponseEntity.ok(Map.of(
                "status", "UP",
                "service", "RouteOps Supply Chain AI",
                "version", "1.0.0"
        ));
    }
}
