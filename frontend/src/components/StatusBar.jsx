import { useState, useEffect } from "react";

export default function StatusBar({ threatLevel, conflictZones }) {
  const [time, setTime] = useState(new Date());

  useEffect(() => {
    const t = setInterval(() => setTime(new Date()), 1000);
    return () => clearInterval(t);
  }, []);

  const criticalCount = conflictZones.filter((z) => z.severity === "critical").length;
  const highCount = conflictZones.filter((z) => z.severity === "high").length;

  const levelColor = {
    GUARDED: "#00e676",
    ELEVATED: "#ffab00",
    HIGH: "#ff6d00",
    SEVERE: "#ff1744",
  }[threatLevel] || "#ffab00";

  return (
    <div className="status-bar">
      <div className="status-item">
        <span className="status-label">THREAT LEVEL</span>
        <span className="status-value" style={{ color: levelColor }}>
          ● {threatLevel}
        </span>
      </div>
      <div className="status-divider" />
      <div className="status-item">
        <span className="status-label">CRITICAL ZONES</span>
        <span className="status-value danger">{criticalCount}</span>
      </div>
      <div className="status-divider" />
      <div className="status-item">
        <span className="status-label">HIGH RISK ZONES</span>
        <span className="status-value warn">{highCount}</span>
      </div>
      <div className="status-divider" />
      <div className="status-item">
        <span className="status-label">UTC</span>
        <span className="status-value mono">
          {time.toUTCString().slice(17, 25)}
        </span>
      </div>
    </div>
  );
}
