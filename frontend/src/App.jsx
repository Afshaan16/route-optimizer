import { useState, useEffect } from "react";
import MapView from "./components/MapView";
import ChatBot from "./components/ChatBot";
import RoutePanel from "./components/RoutePanel";
import StatusBar from "./components/StatusBar";
import "./styles.css";

const CONFLICT_ZONES = [
  { id: 1, name: "Eastern Ukraine", lat: 48.5, lng: 37.5, severity: "critical", radius: 150 },
  { id: 2, name: "Gaza Strip", lat: 31.5, lng: 34.4, severity: "critical", radius: 40 },
  { id: 3, name: "Sudan (Khartoum)", lat: 15.5, lng: 32.5, severity: "high", radius: 100 },
  { id: 4, name: "Myanmar (Rakhine)", lat: 20.1, lng: 92.9, severity: "high", radius: 80 },
  { id: 5, name: "Yemen (Sanaa)", lat: 15.3, lng: 44.2, severity: "critical", radius: 120 },
  { id: 6, name: "Somalia (Mogadishu)", lat: 2.0, lng: 45.3, severity: "medium", radius: 60 },
  { id: 7, name: "DRC (Kivu)", lat: -1.6, lng: 29.0, severity: "high", radius: 90 },
  { id: 8, name: "Mali (Bamako region)", lat: 13.5, lng: -5.0, severity: "medium", radius: 70 },
];

const SUPPLY_ROUTES = [
  {
    id: 1,
    name: "Europe–Asia Northern Corridor",
    origin: "Warsaw, Poland",
    destination: "Almaty, Kazakhstan",
    originCoords: [52.2297, 21.0122],
    destCoords: [43.2220, 76.8512],
    waypoints: [[54.0, 23.0], [55.0, 30.0], [56.0, 38.0], [54.0, 53.0], [52.0, 63.0], [50.0, 70.0]],
    status: "safe",
    riskScore: 12,
    distance: "4,200 km",
    estimatedTime: "3.5 days",
    avoids: ["Eastern Ukraine"],
    mode: "Road + Rail",
  },
  {
    id: 2,
    name: "Middle East Bypass Route",
    origin: "Istanbul, Turkey",
    destination: "Dubai, UAE",
    originCoords: [41.0082, 28.9784],
    destCoords: [25.2048, 55.2708],
    waypoints: [[37.0, 36.0], [33.5, 36.5], [30.0, 39.0], [26.0, 45.0], [25.5, 51.0]],
    status: "caution",
    riskScore: 38,
    distance: "2,800 km",
    estimatedTime: "2.1 days",
    avoids: ["Yemen (Sanaa)"],
    mode: "Road + Sea",
  },
  {
    id: 3,
    name: "African Safe Corridor",
    origin: "Cairo, Egypt",
    destination: "Nairobi, Kenya",
    originCoords: [30.0444, 31.2357],
    destCoords: [-1.2921, 36.8219],
    waypoints: [[25.0, 33.0], [18.0, 34.0], [12.0, 35.0], [5.0, 36.0]],
    status: "caution",
    riskScore: 45,
    distance: "3,600 km",
    estimatedTime: "4.2 days",
    avoids: ["Sudan (Khartoum)", "Somalia (Mogadishu)"],
    mode: "Road",
  },
  {
    id: 4,
    name: "Southeast Asia Maritime Route",
    origin: "Colombo, Sri Lanka",
    destination: "Singapore",
    originCoords: [6.9271, 79.8612],
    destCoords: [1.3521, 103.8198],
    waypoints: [[7.0, 85.0], [6.0, 92.0], [4.0, 98.0], [2.0, 102.0]],
    status: "safe",
    riskScore: 8,
    distance: "2,400 km",
    estimatedTime: "1.8 days",
    avoids: ["Myanmar (Rakhine)"],
    mode: "Maritime",
  },
];

export default function App() {
  const [selectedRoute, setSelectedRoute] = useState(null);
  const [isChatOpen, setIsChatOpen] = useState(false);
  const [activeTab, setActiveTab] = useState("routes");
  const [threatLevel, setThreatLevel] = useState("ELEVATED");

  useEffect(() => {
    const levels = ["GUARDED", "ELEVATED", "HIGH"];
    const interval = setInterval(() => {
      setThreatLevel(levels[Math.floor(Math.random() * levels.length)]);
    }, 30000);
    return () => clearInterval(interval);
  }, []);

  return (
    <div className="app">
      <header className="app-header">
        <div className="header-left">
          <div className="logo-mark">
            <span className="logo-icon">⬡</span>
            <span className="logo-text">ROUTEOPS</span>
            <span className="logo-sub">SUPPLY CHAIN AI</span>
          </div>
        </div>
        <div className="header-center">
          <StatusBar threatLevel={threatLevel} conflictZones={CONFLICT_ZONES} />
        </div>
        <div className="header-right">
          <button
            className={`chat-toggle ${isChatOpen ? "active" : ""}`}
            onClick={() => setIsChatOpen(!isChatOpen)}
          >
            <span className="chat-icon">◈</span>
            AI ADVISOR
            {isChatOpen && <span className="pulse-dot" />}
          </button>
        </div>
      </header>

      <main className="app-body">
        <aside className="sidebar">
          <div className="sidebar-tabs">
            {["routes", "threats", "analytics"].map((tab) => (
              <button
                key={tab}
                className={`tab-btn ${activeTab === tab ? "active" : ""}`}
                onClick={() => setActiveTab(tab)}
              >
                {tab.toUpperCase()}
              </button>
            ))}
          </div>

          <div className="sidebar-content">
            {activeTab === "routes" && (
              <RoutePanel
                routes={SUPPLY_ROUTES}
                selectedRoute={selectedRoute}
                onSelectRoute={setSelectedRoute}
              />
            )}
            {activeTab === "threats" && (
              <div className="threat-list">
                <h3 className="panel-title">ACTIVE CONFLICT ZONES</h3>
                {CONFLICT_ZONES.map((zone) => (
                  <div key={zone.id} className={`threat-card severity-${zone.severity}`}>
                    <div className="threat-header">
                      <span className={`severity-badge ${zone.severity}`}>
                        {zone.severity.toUpperCase()}
                      </span>
                      <span className="threat-radius">{zone.radius}km radius</span>
                    </div>
                    <div className="threat-name">{zone.name}</div>
                    <div className="threat-coords">
                      {zone.lat.toFixed(2)}°N, {zone.lng.toFixed(2)}°E
                    </div>
                  </div>
                ))}
              </div>
            )}
            {activeTab === "analytics" && (
              <div className="analytics-panel">
                <h3 className="panel-title">ROUTE ANALYTICS</h3>
                <div className="stat-grid">
                  <div className="stat-card">
                    <div className="stat-value">4</div>
                    <div className="stat-label">Active Routes</div>
                  </div>
                  <div className="stat-card safe">
                    <div className="stat-value">2</div>
                    <div className="stat-label">Safe Routes</div>
                  </div>
                  <div className="stat-card warn">
                    <div className="stat-value">2</div>
                    <div className="stat-label">Caution Routes</div>
                  </div>
                  <div className="stat-card danger">
                    <div className="stat-value">0</div>
                    <div className="stat-label">Blocked Routes</div>
                  </div>
                </div>
                <div className="risk-breakdown">
                  <h4>Risk Breakdown</h4>
                  {SUPPLY_ROUTES.map((r) => (
                    <div key={r.id} className="risk-bar-row">
                      <span className="risk-bar-label">{r.name.split("–")[0].substring(0, 14)}</span>
                      <div className="risk-bar-track">
                        <div
                          className={`risk-bar-fill ${r.status}`}
                          style={{ width: `${r.riskScore}%` }}
                        />
                      </div>
                      <span className="risk-bar-val">{r.riskScore}%</span>
                    </div>
                  ))}
                </div>
              </div>
            )}
          </div>
        </aside>

        <section className="map-section">
          <MapView
            routes={SUPPLY_ROUTES}
            conflictZones={CONFLICT_ZONES}
            selectedRoute={selectedRoute}
            onSelectRoute={setSelectedRoute}
          />
        </section>

        {isChatOpen && (
          <aside className="chat-panel">
            <ChatBot routes={SUPPLY_ROUTES} conflictZones={CONFLICT_ZONES} />
          </aside>
        )}
      </main>
    </div>
  );
}
