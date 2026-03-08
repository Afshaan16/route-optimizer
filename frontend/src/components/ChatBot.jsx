import { useState, useRef, useEffect } from "react";

const SYSTEM_PROMPT = `You are ATLAS — an elite AI supply chain route advisor specializing in conflict-zone logistics. You analyze geopolitical risks, optimize supply routes, and provide tactical recommendations.

You have access to the following LIVE data:

ACTIVE SUPPLY ROUTES:
1. Europe–Asia Northern Corridor | Warsaw → Almaty | Status: SAFE | Risk: 12% | Mode: Road+Rail | 4,200km | 3.5 days
2. Middle East Bypass Route | Istanbul → Dubai | Status: CAUTION | Risk: 38% | Mode: Road+Sea | 2,800km | 2.1 days  
3. African Safe Corridor | Cairo → Nairobi | Status: CAUTION | Risk: 45% | Mode: Road | 3,600km | 4.2 days
4. Southeast Asia Maritime Route | Colombo → Singapore | Status: SAFE | Risk: 8% | Mode: Maritime | 2,400km | 1.8 days

ACTIVE CONFLICT ZONES:
- Eastern Ukraine: CRITICAL severity, 150km radius
- Gaza Strip: CRITICAL severity, 40km radius
- Sudan (Khartoum): HIGH severity, 100km radius
- Myanmar (Rakhine): HIGH severity, 80km radius
- Yemen (Sanaa): CRITICAL severity, 120km radius
- Somalia (Mogadishu): MEDIUM severity, 60km radius
- DRC (Kivu): HIGH severity, 90km radius
- Mali (Bamako region): MEDIUM severity, 70km radius

Respond in concise, tactical language. Use bullet points for recommendations. Always mention risk scores when discussing routes. Be direct and professional like a military logistics officer.`;

const SUGGESTED_QUESTIONS = [
  "What's the safest route from Warsaw to Dubai?",
  "Which routes avoid active conflict zones?",
  "Compare risk scores for all active routes",
  "What's the fastest route to Singapore?",
  "Are there any critical threats near Middle East routes?",
];

export default function ChatBot({ routes, conflictZones }) {
  const [messages, setMessages] = useState([
    {
      role: "assistant",
      content: "**ATLAS Online.** I'm your AI route optimization advisor. I have real-time access to all active supply routes and conflict zone data. How can I assist your logistics operation today?",
    },
  ]);
  const [input, setInput] = useState("");
  const [loading, setLoading] = useState(false);
  const messagesEndRef = useRef(null);

  useEffect(() => {
    messagesEndRef.current?.scrollIntoView({ behavior: "smooth" });
  }, [messages]);

  async function sendMessage(text) {
    const userMsg = text || input.trim();
    if (!userMsg || loading) return;
    setInput("");

    const newMessages = [...messages, { role: "user", content: userMsg }];
    setMessages(newMessages);
    setLoading(true);

    try {
      const apiMessages = newMessages.map((m) => ({
        role: m.role,
        content: m.content,
      }));

      /*const response = await fetch("https://api.anthropic.com/v1/messages", {
        method: "POST",
        headers: { "Content-Type": "application/json" },
        body: JSON.stringify({
          model: "claude-sonnet-4-20250514",
          max_tokens: 1000,
          system: SYSTEM_PROMPT,
          messages: apiMessages,
        }),
      });

      const data = await response.json();
      const reply = data.content?.[0]?.text || "Unable to retrieve analysis. Please retry.";*/
      const response = await fetch("http://localhost:8080/api/v1/ai/chat", {
        method: "POST",
        headers: { "Content-Type": "application/json" },
        body: JSON.stringify({ messages: apiMessages }),
      });
      const data = await response.json();
      const reply = data.reply || "Unable to retrieve analysis. Please retry.";
      
      setMessages([...newMessages, { role: "assistant", content: reply }]);
    } catch (err) {
      setMessages([
        ...newMessages,
        { role: "assistant", content: "⚠️ Connection to ATLAS interrupted. Check API configuration." },
      ]);
    } finally {
      setLoading(false);
    }
  }

  function renderContent(text) {
    return text
      .split("\n")
      .map((line, i) => {
        if (line.startsWith("**") && line.endsWith("**")) {
          return <div key={i} className="msg-bold">{line.slice(2, -2)}</div>;
        }
        if (line.startsWith("- ") || line.startsWith("• ")) {
          return <div key={i} className="msg-bullet">▸ {line.slice(2)}</div>;
        }
        if (line.startsWith("**")) {
          const parts = line.split(/\*\*(.*?)\*\*/g);
          return (
            <div key={i} className="msg-line">
              {parts.map((p, j) => j % 2 === 1 ? <strong key={j}>{p}</strong> : p)}
            </div>
          );
        }
        return line ? <div key={i} className="msg-line">{line}</div> : <div key={i} className="msg-spacer" />;
      });
  }

  return (
    <div className="chatbot">
      <div className="chat-header">
        <div className="chat-status">
          <span className="status-pulse" />
          <span className="status-name">ATLAS AI ADVISOR</span>
        </div>
        <span className="chat-model">claude-sonnet</span>
      </div>

      <div className="chat-messages">
        {messages.map((msg, i) => (
          <div key={i} className={`chat-msg ${msg.role}`}>
            <div className="msg-avatar">{msg.role === "assistant" ? "◈" : "◎"}</div>
            <div className="msg-bubble">
              {renderContent(msg.content)}
            </div>
          </div>
        ))}
        {loading && (
          <div className="chat-msg assistant">
            <div className="msg-avatar">◈</div>
            <div className="msg-bubble loading">
              <span />
              <span />
              <span />
            </div>
          </div>
        )}
        <div ref={messagesEndRef} />
      </div>

      {messages.length === 1 && (
        <div className="suggested-questions">
          <div className="sq-label">QUICK QUERIES</div>
          {SUGGESTED_QUESTIONS.map((q, i) => (
            <button key={i} className="sq-btn" onClick={() => sendMessage(q)}>
              {q}
            </button>
          ))}
        </div>
      )}

      <div className="chat-input-area">
        <input
          className="chat-input"
          value={input}
          onChange={(e) => setInput(e.target.value)}
          onKeyDown={(e) => e.key === "Enter" && sendMessage()}
          placeholder="Query ATLAS for route analysis..."
          disabled={loading}
        />
        <button
          className={`send-btn ${loading ? "disabled" : ""}`}
          onClick={() => sendMessage()}
          disabled={loading}
        >
          ⟶
        </button>
      </div>
    </div>
  );
}
