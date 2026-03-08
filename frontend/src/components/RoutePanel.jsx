export default function RoutePanel({ routes, selectedRoute, onSelectRoute }) {
  return (
    <div className="route-panel">
      <h3 className="panel-title">ACTIVE SUPPLY ROUTES</h3>
      {routes.map((route) => (
        <div
          key={route.id}
          className={`route-card ${route.status} ${selectedRoute?.id === route.id ? "selected" : ""}`}
          onClick={() => onSelectRoute(selectedRoute?.id === route.id ? null : route)}
        >
          <div className="route-card-header">
            <span className={`route-status-badge ${route.status}`}>
              {route.status.toUpperCase()}
            </span>
            <span className="route-risk">RISK {route.riskScore}%</span>
          </div>
          <div className="route-name">{route.name}</div>
          <div className="route-endpoints">
            <span className="route-origin">{route.origin}</span>
            <span className="route-arrow">→</span>
            <span className="route-dest">{route.destination}</span>
          </div>
          <div className="route-meta">
            <span>🛣 {route.distance}</span>
            <span>⏱ {route.estimatedTime}</span>
            <span>🚚 {route.mode}</span>
          </div>
          {selectedRoute?.id === route.id && (
            <div className="route-avoids">
              <div className="avoids-label">AVOIDS ZONES:</div>
              {route.avoids.map((z) => (
                <span key={z} className="avoids-tag">{z}</span>
              ))}
            </div>
          )}
        </div>
      ))}
    </div>
  );
}
