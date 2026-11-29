# Travel & Customer Support AI Agent

An end-to-end full-stack **Agentic AI Web Application** built with **Java 21, Spring Boot, Spring AI, Google Gemini, React (Vite), and Docker**. The assistant autonomously orchestrates multiple domain tools to search and book flights, find hotels within budget, check destination weather advisories, and manage customer orders and inventory across multi-turn conversations.

**Live Demo:** [https://onrender.com](https://onrender.com)  [https://travel-ai-agent-lkrb.onrender.com]
*(Note: Hosted on Render's free tier—initial wake-up after inactivity may take ~30–50 seconds.)*

---

## Key Features

- **Autonomous Multi-Tool Orchestration (`@Tool`):** Gemini dynamically selects and chains tools in a single prompt:
  - **FlightTools:** Search flights by route (`searchFlights`), inspect flight details (`getFlightDetails`), and book seats with live seat-count updates (`bookFlight`).
  - **HotelTools:** Search hotels by city (`searchHotelsByCity`), filter by nightly INR budget (`searchHotelsUnderBudget`), and book rooms (`bookHotel`).
  - **WeatherTools:** Retrieve destination weather forecasts and travel advisories (`getWeatherByCity`).
  - **OrderTools & InventoryTools:** Track/cancel customer orders and check case-insensitive product stock availability.
- **Stateful Multi-Turn Memory:** Uses Spring AI's `MessageWindowChatMemory` with session-isolated `conversationId` tracking so users can execute follow-up bookings without repeating flight numbers or hotel IDs.
- **Full-Stack React Chat UI:** Responsive dark-mode chat interface with Markdown rendering (`react-markdown`), one-click sample prompt chips, typing indicators, and session reset (`+ New Chat`).
- **Single-Container Multi-Stage Docker Build:** Bundles the compiled React Vite frontend into Spring Boot's static resources inside a lightweight Eclipse Temurin JRE 21 Alpine image.

---

## Tech Stack

- **Backend:** Java 21, Spring Boot, Spring AI (`spring-ai-starter-model-google-genai`), Lombok
- **AI Model:** Google Gemini (`gemini-3.5-flash-lite`)
- **Frontend:** React, Vite, `react-markdown`, CSS3
- **DevOps & Deployment:** Docker (Multi-Stage Build), GitHub, Render

---

## Project Structure

```text
travel-ai-agent/
├── ai-agent-backend/        # Spring Boot + Spring AI backend
│   └── src/main/java/com/substring/agent/backend/
│       ├── config/          # ChatClient, ChatMemory, and @Tool registration
│       ├── controller/      # REST API (/chat) with session support
│       ├── model/           # Java records (Flight, Hotel, WeatherInfo)
│       ├── service/         # ChatService with conversationId advisor
│       └── tools/           # @Tool implementations (Flight, Hotel, Weather, Order, Inventory)
├── frontend/                # React (Vite) chat UI
├── Dockerfile               # 3-stage Docker build (Node -> Maven -> JRE Alpine)
└── .dockerignore
```

---

## Running Locally

### 1. Using Docker (Recommended)
```bash
docker build -t travel-ai-agent .
docker run -p 8081:8081 \
  -e GEMINI_API_KEY="your_gemini_api_key" \
  -e CHAT_MODEL="gemini-3.5-flash-lite" \
  travel-ai-agent
```
Open `http://localhost:8081`.

### 2. Running Backend & Frontend Separately
1. Create `ai-agent-backend/.env`:
   ```env
   GEMINI_API_KEY=your_gemini_api_key
   CHAT_MODEL=gemini-3.5-flash-lite
   ```
2. Start Spring Boot on port `8081` and run the React dev server:
   ```bash
   cd frontend
   npm install
   npm run dev
   ```
