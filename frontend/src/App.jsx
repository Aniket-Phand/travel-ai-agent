import { useState, useRef, useEffect } from "react";
import ReactMarkdown from "react-markdown";
import "./App.css";

const API_BASE_URL = import.meta.env.VITE_API_URL || "";

const SAMPLE_PROMPTS = [
  "Plan a trip from Pune to Goa: check weather, flights, and hotels under ₹6,000",
  "Book 2 seats on flight 6E-512 and 1 room at HTL-104 for 3 nights",
  "What is the status of order 1081?",
  "Do you have WebCam in stock?"
];

function createSessionId() {
  return "session-" + Math.random().toString(36).substring(2, 9);
}

export default function App() {
  const [conversationId, setConversationId] = useState(createSessionId);
  const [messages, setMessages] = useState([
    {
      role: "assistant",
      text: "Hello! I am your **Travel & Support AI Assistant**. Ask me to search/book flights, find hotels within your budget, check destination weather, or track orders and inventory!"
    }
  ]);
  const [input, setInput] = useState("");
  const [loading, setLoading] = useState(false);
  const bottomRef = useRef(null);

  useEffect(() => {
    bottomRef.current?.scrollIntoView({ behavior: "smooth" });
  }, [messages, loading]);

  const sendMessage = async (textToSend) => {
    const trimmed = (textToSend ?? input).trim();
    if (!trimmed || loading) return;

    setMessages((prev) => [...prev, { role: "user", text: trimmed }]);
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
        throw new Error(`Server responded with status ${response.status}`);
      }

      const reply = await response.text();
      setMessages((prev) => [...prev, { role: "assistant", text: reply }]);
    } catch (err) {
      setMessages((prev) => [
        ...prev,
        {
          role: "assistant",
          text: `**Connection Error:** Could not reach the backend server (${err.message}). Make sure Spring Boot is running on port 8081.`
        }
      ]);
    } finally {
      setLoading(false);
    }
  };

  const handleNewChat = () => {
    setConversationId(createSessionId());
    setMessages([
      {
        role: "assistant",
        text: "Started a fresh conversation! How can I help with your travel plans or orders today?"
      }
    ]);
  };

  const handleKeyDown = (e) => {
    if (e.key === "Enter" && !e.shiftKey) {
      e.preventDefault();
      sendMessage();
    }
  };

  return (
    <div className="app-container">
      <header className="chat-header">
        <div>
          <h1>Travel AI Agent</h1>
          <span className="subtitle">Powered by Spring AI &amp; Gemini • Session: {conversationId}</span>
        </div>
        <button className="new-chat-btn" onClick={handleNewChat} disabled={loading}>
          + New Chat
        </button>
      </header>

      <div className="quick-prompts">
        {SAMPLE_PROMPTS.map((prompt, idx) => (
          <button
            key={idx}
            className="chip"
            onClick={() => sendMessage(prompt)}
            disabled={loading}
          >
            {prompt}
          </button>
        ))}
      </div>

      <main className="chat-window">
        {messages.map((msg, idx) => (
          <div key={idx} className={`message-row ${msg.role}`}>
            <div className={`bubble ${msg.role}`}>
              {msg.role === "assistant" ? (
                <ReactMarkdown>{msg.text}</ReactMarkdown>
              ) : (
                <p>{msg.text}</p>
              )}
            </div>
          </div>
        ))}

        {loading && (
          <div className="message-row assistant">
            <div className="bubble assistant typing">
              Agent is checking tools and thinking...
            </div>
          </div>
        )}
        <div ref={bottomRef} />
      </main>

      <footer className="chat-input-area">
        <textarea
          rows={1}
          placeholder="Ask about flights, hotels, weather, or orders... (Enter to send)"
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
      </footer>
    </div>
  );
}
