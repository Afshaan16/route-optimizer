package com.routeoptimizer.repository;

import com.routeoptimizer.model.SupplyRoute;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface SupplyRouteRepository extends JpaRepository<SupplyRoute, Long> {

    List<SupplyRoute> findByIsActiveTrue();

    List<SupplyRoute> findByStatus(SupplyRoute.RouteStatus status);

    @Query("SELECT r FROM SupplyRoute r WHERE r.isActive = true AND r.riskScore <= :maxRisk ORDER BY r.riskScore ASC")
    List<SupplyRoute> findSafeRoutes(int maxRisk);

    @Query("SELECT r FROM SupplyRoute r WHERE r.isActive = true ORDER BY r.riskScore ASC")
    List<SupplyRoute> findAllOrderByRiskAsc();
}
