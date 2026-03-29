# WEATHERSERVICE — Spring AI MCP Server

A Spring Boot MCP (Model Context Protocol) server that exposes **real-time weather and date/time** as callable tools to any MCP-compatible client (Claude Desktop, VS Code Copilot, etc.). It has no built-in chat client — it purely acts as a tool provider, feeding data to whatever AI client connects to it.

---

## How It Works

The server runs over **WebFlux SSE** and registers two tools that an MCP client can invoke on demand:

| Tool | Description |
|---|---|
| `getCurrentDateTime` | Returns the current date and time in the user's local timezone |
| `getweather` | Fetches current weather conditions for a location using its latitude and longitude via the **Azure Maps API** |

When an AI client (e.g. Claude Desktop) needs weather for a city, it resolves the coordinates itself and calls `getweather` with the latitude/longitude. The server hits the Azure Maps Current Conditions endpoint and returns the temperature and unit back to the client.

---

## Prerequisites

| Requirement | Version |
|---|---|
| Java | 17+ |
| Maven | 3.8+ (or use the included `mvnw` wrapper) |
| Azure Maps account | Required for weather data |

### Get an Azure Maps API Key

1. Go to the [Azure Portal](https://portal.azure.com)
2. Create an **Azure Maps** resource
3. Copy the **Primary Key** from the Authentication section

---

## Getting Started

### 1. Clone and configure

Set your Azure Maps API key as an environment variable:

**Windows (PowerShell)**
```powershell
$env:AZURE_KEY="your_azure_maps_key_here"
```

**macOS / Linux**
```bash
export AZURE_KEY=your_azure_maps_key_here
```

### 2. Build

```bash
./mvnw clean install
```

### 3. Run

```bash
./mvnw spring-boot:run
```

The server starts on **port 8082**. The SSE endpoint is available at `http://localhost:8082/sse`.

---

## Configuration

All settings are in `src/main/resources/application.properties`.

```properties
server.port=8082

# MCP Server
spring.ai.mcp.server.name=weatherservice
spring.ai.mcp.server.enabled=true
spring.ai.mcp.server.type=SYNC
spring.ai.mcp.server.sse-endpoint=/sse
spring.ai.mcp.server.sse-message-endpoint=/mcp/message

# Azure Maps key is read from the AZURE_KEY environment variable
```

> **Never hardcode your API key** in `application.properties`. Always pass it via the `AZURE_KEY` environment variable.

---

## Connecting an MCP Client

### Claude Desktop

Add the following to your Claude Desktop MCP config (`claude_desktop_config.json`):

```json
{
  "mcpServers": {
    "weatherservice": {
      "url": "http://localhost:8082/sse"
    }
  }
}
```

Restart Claude Desktop after saving. It will discover the `getCurrentDateTime` and `getweather` tools automatically.

---

## Project Structure

```
weatherservice/
├── src/
│   └── main/
│       ├── java/com/mcp/weatherservice/
│       │   ├── WeatherserviceApplication.java   # Entry point; registers tools as MCP ToolCallbackProvider
│       │   └── DateandTimeService.java          # Defines @Tool methods for weather and date/time
│       └── resources/
│           └── application.properties           # Port, MCP config, logging levels
└── pom.xml                                      # Spring Boot 3.5.0 + Spring AI 1.0.0
```

---

## Tech Stack

- **Spring Boot 3.5.0**
- **Spring AI 1.0.0** — MCP server with WebFlux SSE transport
- **Azure Maps API** — current weather conditions
- **Lombok** — reduces boilerplate

---

## Troubleshooting

**App fails to start with `Could not resolve placeholder 'AZURE_KEY'`**
The `AZURE_KEY` environment variable is not set. Set it before running (see Getting Started above).

**Weather tool returns an error**
Verify your Azure Maps key is valid and the Maps account is active in the Azure Portal.

**MCP client can't connect**
Make sure the app is running and accessible at `http://localhost:8082/sse`. Check that no firewall is blocking port 8082.

**Port conflict**
Change `server.port` in `application.properties` and update the MCP client URL to match.