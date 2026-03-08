package com.routeoptimizer.config;

import com.routeoptimizer.model.ConflictZone;
import com.routeoptimizer.model.SupplyRoute;
import com.routeoptimizer.repository.ConflictZoneRepository;
import com.routeoptimizer.repository.SupplyRouteRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

@Component
public class DataSeeder implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(DataSeeder.class);

    private final SupplyRouteRepository routeRepo;
    private final ConflictZoneRepository zoneRepo;

    public DataSeeder(SupplyRouteRepository routeRepo, ConflictZoneRepository zoneRepo) {
        this.routeRepo = routeRepo;
        this.zoneRepo = zoneRepo;
    }

    @Override
    public void run(String... args) {
        if (routeRepo.count() > 0) return; // Skip if already seeded

        log.info("Seeding database with dummy supply chain data...");

        // ==============================
        // SEED CONFLICT ZONES
        // ==============================
        zoneRepo.save(makeZone("Eastern Ukraine", 48.5, 37.5, ConflictZone.Severity.critical, 150,
                "Active armed conflict in Donetsk/Luhansk regions"));
        zoneRepo.save(makeZone("Gaza Strip", 31.5, 34.4, ConflictZone.Severity.critical, 40,
                "Ongoing military operations"));
        zoneRepo.save(makeZone("Sudan (Khartoum)", 15.5, 32.5, ConflictZone.Severity.high, 100,
                "Civil war between SAF and RSF forces"));
        zoneRepo.save(makeZone("Myanmar (Rakhine)", 20.1, 92.9, ConflictZone.Severity.high, 80,
                "Military junta conflict with resistance forces"));
        zoneRepo.save(makeZone("Yemen (Sanaa)", 15.3, 44.2, ConflictZone.Severity.critical, 120,
                "Houthi-controlled areas, maritime threats"));
        zoneRepo.save(makeZone("Somalia (Mogadishu)", 2.0, 45.3, ConflictZone.Severity.medium, 60,
                "Al-Shabaab activity, piracy risk"));
        zoneRepo.save(makeZone("DRC (Kivu)", -1.6, 29.0, ConflictZone.Severity.high, 90,
                "M23 rebel activity in eastern DRC"));
        zoneRepo.save(makeZone("Mali (Bamako region)", 13.5, -5.0, ConflictZone.Severity.medium, 70,
                "Jihadist insurgency in Sahel region"));

        // ==============================
        // SEED SUPPLY ROUTES
        // ==============================
        routeRepo.save(makeRoute(
                "Europe–Asia Northern Corridor",
                "Warsaw, Poland", 52.2297, 21.0122,
                "Almaty, Kazakhstan", 43.2220, 76.8512,
                "[[54.0,23.0],[55.0,30.0],[56.0,38.0],[54.0,53.0],[52.0,63.0],[50.0,70.0]]",
                SupplyRoute.RouteStatus.safe, 12,
                "4,200 km", "3.5 days", "Road + Rail",
                "Eastern Ukraine"
        ));

        routeRepo.save(makeRoute(
                "Middle East Bypass Route",
                "Istanbul, Turkey", 41.0082, 28.9784,
                "Dubai, UAE", 25.2048, 55.2708,
                "[[37.0,36.0],[33.5,36.5],[30.0,39.0],[26.0,45.0],[25.5,51.0]]",
                SupplyRoute.RouteStatus.caution, 38,
                "2,800 km", "2.1 days", "Road + Sea",
                "Yemen (Sanaa)"
        ));

        routeRepo.save(makeRoute(
                "African Safe Corridor",
                "Cairo, Egypt", 30.0444, 31.2357,
                "Nairobi, Kenya", -1.2921, 36.8219,
                "[[25.0,33.0],[18.0,34.0],[12.0,35.0],[5.0,36.0]]",
                SupplyRoute.RouteStatus.caution, 45,
                "3,600 km", "4.2 days", "Road",
                "Sudan (Khartoum),Somalia (Mogadishu)"
        ));

        routeRepo.save(makeRoute(
                "Southeast Asia Maritime Route",
                "Colombo, Sri Lanka", 6.9271, 79.8612,
                "Singapore", 1.3521, 103.8198,
                "[[7.0,85.0],[6.0,92.0],[4.0,98.0],[2.0,102.0]]",
                SupplyRoute.RouteStatus.safe, 8,
                "2,400 km", "1.8 days", "Maritime",
                "Myanmar (Rakhine)"
        ));

        log.info("Database seeded: {} routes, {} conflict zones", routeRepo.count(), zoneRepo.count());
    }

    private ConflictZone makeZone(String name, double lat, double lng,
                                   ConflictZone.Severity severity, int radius, String desc) {
        ConflictZone z = new ConflictZone();
        z.setName(name);
        z.setLatitude(lat);
        z.setLongitude(lng);
        z.setSeverity(severity);
        z.setRadiusKm(radius);
        z.setDescription(desc);
        z.setIsActive(true);
        return z;
    }

    private SupplyRoute makeRoute(String name, String origin, double oLat, double oLng,
                                   String dest, double dLat, double dLng,
                                   String waypointsJson, SupplyRoute.RouteStatus status,
                                   int risk, String distance, String time, String mode, String avoids) {
        SupplyRoute r = new SupplyRoute();
        r.setName(name);
        r.setOrigin(origin);
        r.setOriginLat(oLat);
        r.setOriginLng(oLng);
        r.setDestination(dest);
        r.setDestLat(dLat);
        r.setDestLng(dLng);
        r.setWaypointsJson(waypointsJson);
        r.setStatus(status);
        r.setRiskScore(risk);
        r.setDistance(distance);
        r.setEstimatedTime(time);
        r.setTransportMode(mode);
        r.setAvoidsZones(avoids);
        r.setIsActive(true);
        return r;
    }
}
