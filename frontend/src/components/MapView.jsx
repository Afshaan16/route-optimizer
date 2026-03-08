import { useEffect, useRef, useState } from "react";

const SEVERITY_COLORS = {
  critical: "#ff1744",
  high: "#ff6d00",
  medium: "#ffd600",
};

const ROUTE_COLORS = {
  safe: "#00e676",
  caution: "#ffab00",
  blocked: "#ff1744",
};

export default function MapView({ routes, conflictZones, selectedRoute, onSelectRoute }) {
  const mapRef = useRef(null);
  const mapInstance = useRef(null);
  const layersRef = useRef([]);
  const [mapReady, setMapReady] = useState(false);
  const [tooltip, setTooltip] = useState(null);

  useEffect(() => {
    if (mapInstance.current || !mapRef.current) return;

    const L = window.L;
    if (!L) return;

    const map = L.map(mapRef.current, {
      center: [30, 40],
      zoom: 3,
      zoomControl: false,
      attributionControl: false,
    });

    // Dark tactical tile layer
    L.tileLayer(
      "https://{s}.basemaps.cartocdn.com/dark_all/{z}/{x}/{y}{r}.png",
      { subdomains: "abcd", maxZoom: 19 }
    ).addTo(map);

    L.control.zoom({ position: "bottomright" }).addTo(map);

    mapInstance.current = map;
    setMapReady(true);
  }, []);

  useEffect(() => {
    if (!mapReady || !mapInstance.current) return;
    const L = window.L;
    const map = mapInstance.current;

    // Clear old layers
    layersRef.current.forEach((l) => map.removeLayer(l));
    layersRef.current = [];

    // Draw conflict zones
    conflictZones.forEach((zone) => {
      const color = SEVERITY_COLORS[zone.severity];

      const circle = L.circle([zone.lat, zone.lng], {
        radius: zone.radius * 1000,
        color,
        fillColor: color,
        fillOpacity: 0.15,
        weight: 1.5,
        dashArray: "6 4",
      }).addTo(map);

      const pulseIcon = L.divIcon({
        className: "",
        html: `<div style="
          width:12px;height:12px;border-radius:50%;
          background:${color};
          box-shadow:0 0 0 0 ${color}88;
          animation:pulse-ring 1.5s ease-out infinite;
        "></div>`,
        iconSize: [12, 12],
        iconAnchor: [6, 6],
      });

      const marker = L.marker([zone.lat, zone.lng], { icon: pulseIcon })
        .addTo(map)
        .bindTooltip(
          `<div class="map-tooltip"><strong>${zone.name}</strong><br/>Severity: ${zone.severity.toUpperCase()}<br/>Radius: ${zone.radius}km</div>`,
          { className: "custom-tooltip", sticky: true }
        );

      layersRef.current.push(circle, marker);
    });

    // Draw routes
    routes.forEach((route) => {
      const isSelected = selectedRoute?.id === route.id;
      const color = ROUTE_COLORS[route.status];
      const allPoints = [route.originCoords, ...route.waypoints, route.destCoords];

      const line = L.polyline(allPoints, {
        color,
        weight: isSelected ? 4 : 2,
        opacity: isSelected ? 1 : 0.6,
        dashArray: route.status === "caution" ? "10 6" : null,
      })
        .addTo(map)
        .on("click", () => onSelectRoute(route))
        .bindTooltip(
          `<div class="map-tooltip"><strong>${route.name}</strong><br/>Risk: ${route.riskScore}% | ${route.mode}</div>`,
          { className: "custom-tooltip", sticky: true }
        );

      // Origin marker
      const originIcon = L.divIcon({
        className: "",
        html: `<div style="width:10px;height:10px;border-radius:50%;background:#00b4d8;border:2px solid #fff;"></div>`,
        iconSize: [10, 10], iconAnchor: [5, 5],
      });
      const destIcon = L.divIcon({
        className: "",
        html: `<div style="width:10px;height:10px;border-radius:50%;background:${color};border:2px solid #fff;"></div>`,
        iconSize: [10, 10], iconAnchor: [5, 5],
      });

      const originMarker = L.marker(route.originCoords, { icon: originIcon }).addTo(map)
        .bindTooltip(`<div class="map-tooltip">${route.origin}</div>`, { className: "custom-tooltip" });
      const destMarker = L.marker(route.destCoords, { icon: destIcon }).addTo(map)
        .bindTooltip(`<div class="map-tooltip">${route.destination}</div>`, { className: "custom-tooltip" });

      layersRef.current.push(line, originMarker, destMarker);
    });
  }, [mapReady, routes, conflictZones, selectedRoute]);

  // Zoom to selected route
  useEffect(() => {
    if (!mapReady || !mapInstance.current || !selectedRoute) return;
    const L = window.L;
    const bounds = L.latLngBounds(
      [selectedRoute.originCoords, selectedRoute.destCoords, ...selectedRoute.waypoints]
    );
    mapInstance.current.fitBounds(bounds, { padding: [60, 60] });
  }, [selectedRoute, mapReady]);

  return (
    <div className="map-container">
      <div ref={mapRef} className="leaflet-map" />
      <div className="map-legend">
        <div className="legend-title">LEGEND</div>
        <div className="legend-item"><span className="legend-dot safe"></span> Safe Route</div>
        <div className="legend-item"><span className="legend-dot caution"></span> Caution Route</div>
        <div className="legend-item"><span className="legend-dot blocked"></span> Blocked</div>
        <div className="legend-divider" />
        <div className="legend-item"><span className="legend-dot critical"></span> Critical Zone</div>
        <div className="legend-item"><span className="legend-dot high"></span> High Risk Zone</div>
        <div className="legend-item"><span className="legend-dot medium"></span> Medium Risk</div>
      </div>
    </div>
  );
}
