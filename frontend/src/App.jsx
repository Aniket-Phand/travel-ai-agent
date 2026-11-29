import { useState, useRef, useEffect } from "react";
import ReactMarkdown from "react-markdown";
import { QUICK_ACTIONS, SANDBOX_DATA } from "./data";
import "./App.css";

const API_BASE_URL = import.meta.env.VITE_API_URL || "";

function createSessionId() {
  return "sess-" + Math.random().toString(36).substring(2, 8);
}

function formatTime() {
  return new Date().toLocaleTimeString([], { hour: "2-digit", minute: "2-digit" });
}

export default function App() {
  const [theme, setTheme] = useState(() => localStorage.getItem("ai-agent-theme") || "dark");
  const [sidebarOpen, setSidebarOpen] = useState(false);
  const [conversationId, setConversationId] = useState(createSessionId);
  const [messages, setMessages] = useState([
    {
      role: "assistant",
      time: formatTime(),
      text: "Welcome! I am your **Travel & Customer Support AI Agent** powered by **Spring AI & Google Gemini**.\n\nI can autonomously chain tools to:\n- **Search & book flights** across domestic and international routes\n- **Find & reserve hotels** filtered by city and nightly budget\n- **Check destination weather** and travel advisories\n- **Track/cancel orders** and inspect **product inventory**\n\nPick a quick prompt from the sidebar or type your request below!"
    }
  ]);
  const [input, setInput] = useState("");
  const [loading, setLoading] = useState(false);
  const [copiedIdx, setCopiedIdx] = useState(null);
  const bottomRef = useRef(null);

  useEffect(() => {
    document.documentElement.setAttribute("data-theme", theme);
    localStorage.setItem("ai-agent-theme", theme);
  }, [theme]);

  useEffect(() => {
    bottomRef.current?.scrollIntoView({ behavior: "smooth" });
  }, [messages, loading]);

  const toggleTheme = () => {
    setTheme((prev) => (prev === "dark" ? "light" : "dark"));
  };

  const sendMessage = async (textToSend) => {
    const trimmed = (textToSend ?? input).trim();
    if (!trimmed || loading) return;

    setSidebarOpen(false);
    setMessages((prev) => [...prev, { role: "user", text: trimmed, time: formatTime() }]);
    setInput("");
    setLoading(true);

    try {
      const response = await fetch(
        `${API_BASE_URL}/chat?conversationId=${encodeURIComponent(conversationId)}`,
        {
          method: "POST",
          headers: { "Content-Type": "text/plain" },
          body: trimmed
        }
      );

      if (!response.ok) {
        throw new Error(`HTTP ${response.status}`);
      }

      const reply = await response.text();
      setMessages((prev) => [...prev, { role: "assistant", text: reply, time: formatTime() }]);
    } catch (err) {
      setMessages((prev) => [
        ...prev,
        {
          role: "assistant",
          time: formatTime(),
          text: `**Connection Error:** Could not reach the backend server (${err.message}). If deployed on Render's free tier, the container may be waking up—please retry in 30 seconds.`
        }
      ]);
    } finally {
      setLoading(false);
    }
  };

  const handleNewChat = () => {
    setConversationId(createSessionId());
    setSidebarOpen(false);
    setMessages([
      {
        role: "assistant",
        time: formatTime(),
        text: "Started a **new conversation session** with fresh memory. How can I help you today?"
      }
    ]);
  };

  const handleCopy = (text, idx) => {
    navigator.clipboard.writeText(text);
    setCopiedIdx(idx);
    setTimeout(() => setCopiedIdx(null), 1800);
  };

  const handleKeyDown = (e) => {
    if (e.key === "Enter" && !e.shiftKey) {
      e.preventDefault();
      sendMessage();
    }
  };

  return (
    <div className="layout-shell">
      {sidebarOpen && <div className="sidebar-backdrop" onClick={() => setSidebarOpen(false)} />}

      <aside className={`sidebar ${sidebarOpen ? "open" : ""}`}>
        <div className="sidebar-top">
          <div className="brand">
            <span className="brand-icon">AI</span>
            <div>
              <h2>Travel AI Agent</h2>
              <p>Spring AI | Gemini | Docker</p>
            </div>
          </div>
          <button
            className="close-sidebar-btn"
            onClick={() => setSidebarOpen(false)}
            aria-label="Close menu"
          >
            X
          </button>
        </div>

        <button className="new-chat-btn" onClick={handleNewChat} disabled={loading}>
          + New Conversation
        </button>

        <div className="sidebar-section">
          <h3>Try Sample Prompts</h3>
          <div className="prompt-list">
            {QUICK_ACTIONS.map((item, idx) => (
              <button
                key={idx}
                className="prompt-card"
                onClick={() => sendMessage(item.prompt)}
                disabled={loading}
              >
                <span className="prompt-tag">{item.category}</span>
                <span className="prompt-title">{item.label}</span>
              </button>
            ))}
          </div>
        </div>

        <div className="sidebar-section sandbox-box">
          <h3>Available Demo Data</h3>
          {SANDBOX_DATA.map((group, idx) => (
            <div key={idx} className="sandbox-item">
              <strong>{group.title}:</strong> <span>{group.items}</span>
            </div>
          ))}
        </div>

        <div className="sidebar-footer">
          <span className="status-dot" />
          <span>
            Session: <code>{conversationId}</code>
          </span>
        </div>
      </aside>

      <div className="chat-main">
        <header className="top-bar">
          <div className="top-bar-left">
            <button
              className="menu-btn"
              onClick={() => setSidebarOpen(true)}
              aria-label="Open sidebar"
            >
              Menu
            </button>
            <div>
              <h1>Travel &amp; Support Assistant</h1>
              <span className="session-pill">Memory Active | {conversationId}</span>
            </div>
          </div>

          <div className="top-bar-actions">
            <button
              className="icon-btn"
              onClick={toggleTheme}
              title={`Switch to ${theme === "dark" ? "Light" : "Dark"} Mode`}
            >
              {theme === "dark" ? "Light Mode" : "Dark Mode"}
            </button>
            <button className="mobile-new-btn" onClick={handleNewChat} disabled={loading}>
              + New
            </button>
          </div>
        </header>

        <div className="mobile-chips">
          {QUICK_ACTIONS.map((item, idx) => (
            <button
              key={idx}
              className="chip"
              onClick={() => sendMessage(item.prompt)}
              disabled={loading}
            >
              {item.label}
            </button>
          ))}
        </div>

        <main className="messages-area">
          {messages.map((msg, idx) => (
            <div key={idx} className={`msg-wrapper ${msg.role}`}>
              <div className="avatar">{msg.role === "assistant" ? "AI" : "You"}</div>
              <div className="msg-content">
                <div className={`bubble ${msg.role}`}>
                  {msg.role === "assistant" ? (
                    <ReactMarkdown>{msg.text}</ReactMarkdown>
                  ) : (
                    <p>{msg.text}</p>
                  )}
                </div>
                <div className="msg-meta">
                  <span>{msg.time}</span>
                  {msg.role === "assistant" && (
                    <button className="copy-btn" onClick={() => handleCopy(msg.text, idx)}>
                      {copiedIdx === idx ? "Copied" : "Copy"}
                    </button>
                  )}
                </div>
              </div>
            </div>
          ))}

          {loading && (
            <div className="msg-wrapper assistant">
              <div className="avatar">AI</div>
              <div className="msg-content">
                <div className="bubble assistant typing-bubble">
                  <span className="dot" />
                  <span className="dot" />
                  <span className="dot" />
                  <span className="typing-text">Executing tools &amp; generating response...</span>
                </div>
              </div>
            </div>
          )}
          <div ref={bottomRef} />
        </main>

        <footer className="composer-wrapper">
          <div className="composer-box">
            <textarea
              rows={1}
              placeholder="Ask about flights, hotels, weather, or orders..."
              value={input}
              onChange={(e) => setInput(e.target.value)}
              onKeyDown={handleKeyDown}
              disabled={loading}
            />
            <button
              className="send-btn"
              onClick={() => sendMessage()}
              disabled={loading || !input.trim()}
            >
              Send
            </button>
          </div>
        </footer>
      </div>
    </div>
  );
}
