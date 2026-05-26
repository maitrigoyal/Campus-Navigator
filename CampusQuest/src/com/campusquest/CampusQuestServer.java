package com.campusquest;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;
import com.sun.net.httpserver.HttpServer;

import java.io.File;
import java.io.IOException;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.nio.file.Files;
import java.util.List;

public class CampusQuestServer {
    private HttpServer server;
    private Graph graph;
    private SearchSystem searchSystem;
    private HistoryFavoritesSystem historyFavoritesSystem;

    public CampusQuestServer(int port, Graph graph, SearchSystem searchSystem, HistoryFavoritesSystem historyFavoritesSystem) throws IOException {
        this.graph = graph;
        this.searchSystem = searchSystem;
        this.historyFavoritesSystem = historyFavoritesSystem;

        server = HttpServer.create(new InetSocketAddress(port), 0);
        
        server.createContext("/", new StaticFileHandler("web/index.html", "text/html"));
        server.createContext("/styles.css", new StaticFileHandler("web/styles.css", "text/css"));
        server.createContext("/app.js", new StaticFileHandler("web/app.js", "application/javascript"));
        server.createContext("/data.js", new StaticFileHandler("web/data.js", "application/javascript"));

        // API endpoints
        server.createContext("/api/locations", new ApiLocationsHandler());
        server.createContext("/api/edges", new ApiEdgesHandler());
        server.createContext("/api/search", new ApiSearchHandler());
        server.createContext("/api/path", new ApiPathHandler());
        server.createContext("/api/favorites", new ApiFavoritesHandler());
        server.createContext("/api/history", new ApiHistoryHandler());

        server.setExecutor(null);
    }

    public void start() {
        server.start();
        System.out.println("CampusQuest Server started successfully on port " + server.getAddress().getPort());
    }

    // --- HANDLERS ---
    
    // Abstract base class for API handlers to simplify CORS and JSON responses
    abstract class ApiHandler implements HttpHandler {
        @Override
        public void handle(HttpExchange exchange) throws IOException {
            exchange.getResponseHeaders().add("Access-Control-Allow-Origin", "*");
            exchange.getResponseHeaders().add("Content-Type", "application/json");
            
            if (exchange.getRequestMethod().equalsIgnoreCase("OPTIONS")) {
                exchange.getResponseHeaders().add("Access-Control-Allow-Methods", "GET, POST, DELETE, OPTIONS");
                exchange.getResponseHeaders().add("Access-Control-Allow-Headers", "Content-Type,Authorization");
                exchange.sendResponseHeaders(204, -1);
                return;
            }

            try {
                processRequest(exchange);
            } catch (Exception e) {
                e.printStackTrace();
                sendJsonResponse(exchange, 500, "{\"error\":\"" + e.getMessage() + "\"}");
            }
        }
        
        protected abstract void processRequest(HttpExchange exchange) throws IOException;

        protected void sendJsonResponse(HttpExchange exchange, int statusCode, String jsonResponse) throws IOException {
            byte[] bytes = jsonResponse.getBytes("UTF-8");
            exchange.sendResponseHeaders(statusCode, bytes.length);
            OutputStream os = exchange.getResponseBody();
            os.write(bytes);
            os.close();
        }
        
        // Simple manual JSON conversion because no external libraries are allowed
        protected String locationToJson(Location loc) {
            return String.format("{\"id\":\"%s\",\"name\":\"%s\",\"type\":\"%s\",\"timings\":\"%s\",\"capacity\":%d,\"contact\":\"%s\",\"x\":%d,\"y\":%d}",
                    escape(loc.getId()), escape(loc.getName()), escape(loc.getType()), escape(loc.getTimings()), loc.getCapacity(), escape(loc.getContact()), loc.getX(), loc.getY());
        }
        
        protected String locationListToJson(List<Location> list) {
            StringBuilder sb = new StringBuilder("[");
            for (int i = 0; i < list.size(); i++) {
                sb.append(locationToJson(list.get(i)));
                if (i < list.size() - 1) sb.append(",");
            }
            sb.append("]");
            return sb.toString();
        }
        
        protected String stringListToJson(List<String> list) {
             StringBuilder sb = new StringBuilder("[");
             for(int i=0; i<list.size(); i++){
                 sb.append("\"").append(escape(list.get(i))).append("\"");
                 if(i < list.size()-1) sb.append(",");
             }
             sb.append("]");
             return sb.toString();
        }

        private String escape(String s) {
            if (s == null) return "";
            return s.replace("\"", "\\\"").replace("\n", "").replace("\r", "");
        }
    }

    class ApiLocationsHandler extends ApiHandler {
        @Override
        protected void processRequest(HttpExchange exchange) throws IOException {
            if ("GET".equals(exchange.getRequestMethod())) {
                String json = locationListToJson(List.copyOf(graph.getAllLocations()));
                sendJsonResponse(exchange, 200, json);
            } else {
                sendJsonResponse(exchange, 405, "{\"error\":\"Method Not Allowed\"}");
            }
        }
    }

    class ApiEdgesHandler extends ApiHandler {
        @Override
        protected void processRequest(HttpExchange exchange) throws IOException {
            if ("GET".equals(exchange.getRequestMethod())) {
                List<Graph.EdgeData> edges = graph.getAllEdges();
                StringBuilder sb = new StringBuilder("[");
                for (int i = 0; i < edges.size(); i++) {
                    Graph.EdgeData e = edges.get(i);
                    sb.append(String.format("{\"source\":\"%s\",\"target\":\"%s\",\"distance\":%d}", e.source, e.target, e.distance));
                    if (i < edges.size() - 1) sb.append(",");
                }
                sb.append("]");
                sendJsonResponse(exchange, 200, sb.toString());
            } else {
                sendJsonResponse(exchange, 405, "{\"error\":\"Method Not Allowed\"}");
            }
        }
    }

    class ApiSearchHandler extends ApiHandler {
        @Override
        protected void processRequest(HttpExchange exchange) throws IOException {
            if ("GET".equals(exchange.getRequestMethod())) {
                String query = exchange.getRequestURI().getQuery(); // e.g. q=Library
                String searchTerm = "";
                if (query != null && query.startsWith("q=")) {
                    searchTerm = query.substring(2);
                }
                
                List<Location> results = searchSystem.search(searchTerm);
                sendJsonResponse(exchange, 200, locationListToJson(results));
            } else {
                sendJsonResponse(exchange, 405, "{\"error\":\"Method Not Allowed\"}");
            }
        }
    }

    class ApiPathHandler extends ApiHandler {
        @Override
        protected void processRequest(HttpExchange exchange) throws IOException {
            if ("GET".equals(exchange.getRequestMethod())) {
                String query = exchange.getRequestURI().getQuery(); // src=A&dest=B
                String src = null, dest = null;
                if (query != null) {
                    for (String param : query.split("&")) {
                        String[] pair = param.split("=");
                        if (pair.length == 2) {
                            if (pair[0].equals("src")) src = pair[1];
                            if (pair[0].equals("dest")) dest = pair[1];
                        }
                    }
                }
                
                if (src == null || dest == null) {
                    sendJsonResponse(exchange, 400, "{\"error\":\"Missing src or dest\"}");
                    return;
                }
                
                Graph.PathResult result = graph.findShortestPath(src, dest);
                if (result == null) {
                    sendJsonResponse(exchange, 404, "{\"error\":\"Path not found\"}");
                } else {
                    String json = String.format("{\"distance\":%d, \"path\":%s}", 
                            result.totalDistance, locationListToJson(result.path));
                    sendJsonResponse(exchange, 200, json);
                }
            } else {
                sendJsonResponse(exchange, 405, "{\"error\":\"Method Not Allowed\"}");
            }
        }
    }
    
    class ApiFavoritesHandler extends ApiHandler {
        @Override
        protected void processRequest(HttpExchange exchange) throws IOException {
            String method = exchange.getRequestMethod();
            if ("GET".equals(method)) {
                sendJsonResponse(exchange, 200, stringListToJson(historyFavoritesSystem.getFavorites()));
            } else if ("POST".equals(method)) {
                String query = exchange.getRequestURI().getQuery(); // id=A
                if (query != null && query.startsWith("id=")) {
                    historyFavoritesSystem.addFavorite(query.substring(3));
                    sendJsonResponse(exchange, 200, "{\"status\":\"success\"}");
                } else {
                    sendJsonResponse(exchange, 400, "{\"error\":\"Missing id\"}");
                }
            } else if ("DELETE".equals(method)) {
                String query = exchange.getRequestURI().getQuery(); // id=A
                if (query != null && query.startsWith("id=")) {
                    historyFavoritesSystem.removeFavorite(query.substring(3));
                    sendJsonResponse(exchange, 200, "{\"status\":\"success\"}");
                } else {
                    sendJsonResponse(exchange, 400, "{\"error\":\"Missing id\"}");
                }
            } else {
                sendJsonResponse(exchange, 405, "{\"error\":\"Method Not Allowed\"}");
            }
        }
    }

    class ApiHistoryHandler extends ApiHandler {
        @Override
        protected void processRequest(HttpExchange exchange) throws IOException {
            String method = exchange.getRequestMethod();
            if ("GET".equals(method)) {
                sendJsonResponse(exchange, 200, stringListToJson(historyFavoritesSystem.getHistory()));
            } else if ("POST".equals(method)) {
                String query = exchange.getRequestURI().getQuery(); // id=A
                if (query != null && query.startsWith("id=")) {
                    historyFavoritesSystem.addToHistory(query.substring(3));
                    sendJsonResponse(exchange, 200, "{\"status\":\"success\"}");
                } else {
                     sendJsonResponse(exchange, 400, "{\"error\":\"Missing id\"}");
                }
            } else {
                sendJsonResponse(exchange, 405, "{\"error\":\"Method Not Allowed\"}");
            }
        }
    }

    // Static files handler (for HTML, CSS, JS)
    class StaticFileHandler implements HttpHandler {
        private String filePath;
        private String contentType;

        public StaticFileHandler(String filePath, String contentType) {
            this.filePath = filePath;
            this.contentType = contentType;
        }

        @Override
        public void handle(HttpExchange exchange) throws IOException {
            File file = new File(filePath);
            if (!file.exists()) {
                String response = "404 (Not Found)\n";
                exchange.sendResponseHeaders(404, response.length());
                OutputStream os = exchange.getResponseBody();
                os.write(response.getBytes());
                os.close();
                return;
            }

            exchange.getResponseHeaders().add("Content-Type", contentType);
            exchange.sendResponseHeaders(200, file.length());
            try (OutputStream os = exchange.getResponseBody()) {
                Files.copy(file.toPath(), os);
            }
        }
    }
}
