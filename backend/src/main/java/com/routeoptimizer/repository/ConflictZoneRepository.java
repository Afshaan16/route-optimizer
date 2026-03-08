package com.routeoptimizer.repository;

import com.routeoptimizer.model.ConflictZone;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface ConflictZoneRepository extends JpaRepository<ConflictZone, Long> {
    List<ConflictZone> findByIsActiveTrue();
    List<ConflictZone> findBySeverity(ConflictZone.Severity severity);
}
