import com.sun.net.httpserver.HttpServer;
import com.sun.net.httpserver.HttpHandler;
import com.sun.net.httpserver.HttpExchange;
import java.io.*;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

public class FeedbackServer {
    private static final int PORT = 8080;
    private static final Map<String, Integer> ratingCounts = new ConcurrentHashMap<>();
    private static final Map<String, Integer> subjectCounts = new ConcurrentHashMap<>();
    private static final List<Feedback> feedbacks = new ArrayList<>();
    
    public static void main(String[] args) throws IOException {
        // Initialize rating counts
        ratingCounts.put("Excellent", 0);
        ratingCounts.put("Good", 0);
        ratingCounts.put("Average", 0);
        ratingCounts.put("Poor", 0);
        
        HttpServer server = HttpServer.create(new InetSocketAddress(PORT), 0);
        
        // Handle CORS for all requests
        // Use API namespace to avoid clashing with /results.html static file
        server.createContext("/api/submit", new SubmitHandler());
        server.createContext("/api/results", new ResultsHandler());
        server.createContext("/api/clear", new ClearDataHandler());
        server.createContext("/", new StaticFileHandler());
        
        server.setExecutor(null);
        server.start();
        
        System.out.println("============================================");
        System.out.println("Course Feedback Server is running!");
        System.out.println("Server started on http://localhost:" + PORT);
        System.out.println("Open http://localhost:" + PORT + "/login.html in your browser");
        System.out.println("============================================");
    }
    
    static class SubmitHandler implements HttpHandler {
        @Override
        public void handle(HttpExchange exchange) throws IOException {
            // Enable CORS
            setCorsHeaders(exchange);
            
            if ("OPTIONS".equals(exchange.getRequestMethod())) {
                exchange.sendResponseHeaders(200, -1);
                return;
            }
            
            if ("POST".equals(exchange.getRequestMethod())) {
                try {
                    // Read request body
                    BufferedReader reader = new BufferedReader(
                        new InputStreamReader(exchange.getRequestBody(), StandardCharsets.UTF_8));
                    StringBuilder requestBody = new StringBuilder();
                    String line;
                    while ((line = reader.readLine()) != null) {
                        requestBody.append(line);
                    }
                    
                    // Parse JSON
                    String json = requestBody.toString();
                    Feedback feedback = parseJsonToFeedback(json);
                    
                    // Store feedback
                    feedbacks.add(feedback);
                    
                    // Update rating counts
                    String rating = feedback.getRating();
                    ratingCounts.put(rating, ratingCounts.getOrDefault(rating, 0) + 1);
                    
                    // Update subject counts
                    String subject = feedback.getCourse();
                    subjectCounts.put(subject, subjectCounts.getOrDefault(subject, 0) + 1);
                    
                    System.out.println("New feedback received: " + feedback.getName() + 
                                     " - " + feedback.getRating());
                    System.out.println("Total feedbacks: " + feedbacks.size());
                    
                    // Send success response
                    String response = "{\"status\":\"success\",\"message\":\"Feedback submitted successfully\"}";
                    exchange.sendResponseHeaders(200, response.length());
                    OutputStream os = exchange.getResponseBody();
                    os.write(response.getBytes(StandardCharsets.UTF_8));
                    os.close();
                } catch (Exception e) {
                    System.err.println("Error processing feedback: " + e.getMessage());
                    e.printStackTrace();
                    String error = "{\"status\":\"error\",\"message\":\"" + e.getMessage() + "\"}";
                    exchange.sendResponseHeaders(500, error.length());
                    OutputStream os = exchange.getResponseBody();
                    os.write(error.getBytes(StandardCharsets.UTF_8));
                    os.close();
                }
            } else {
                exchange.sendResponseHeaders(405, -1); // Method not allowed
                exchange.close();
            }
        }
    }
    
    static class ResultsHandler implements HttpHandler {
        @Override
        public void handle(HttpExchange exchange) throws IOException {
            // Enable CORS
            setCorsHeaders(exchange);
            
            if ("GET".equals(exchange.getRequestMethod())) {
                try {
                    // Calculate statistics
                    int total = feedbacks.size();
                    int excellent = ratingCounts.getOrDefault("Excellent", 0);
                    int good = ratingCounts.getOrDefault("Good", 0);
                    int average = ratingCounts.getOrDefault("Average", 0);
                    int poor = ratingCounts.getOrDefault("Poor", 0);
                    
                    // Create subject counts JSON
                    StringBuilder subjectsJson = new StringBuilder();
                    subjectsJson.append("\"subjects\": {");
                    int count = 0;
                    for (Map.Entry<String, Integer> entry : subjectCounts.entrySet()) {
                        if (count > 0) subjectsJson.append(",");
                        subjectsJson.append(String.format("\"%s\": %d", entry.getKey(), entry.getValue()));
                        count++;
                    }
                    subjectsJson.append("}");

                    // Create JSON response
                    String json = String.format(
                        "{ \"total\": %d, \"excellent\": %d, \"good\": %d, \"average\": %d, \"poor\": %d, %s }",
                        total, excellent, good, average, poor, subjectsJson.toString()
                    );
                    
                    exchange.getResponseHeaders().set("Content-Type", "application/json");
                    exchange.sendResponseHeaders(200, json.length());
                    OutputStream os = exchange.getResponseBody();
                    os.write(json.getBytes(StandardCharsets.UTF_8));
                    os.close();
                } catch (Exception e) {
                    System.err.println("Error getting results: " + e.getMessage());
                    e.printStackTrace();
                    exchange.sendResponseHeaders(500, -1);
                    exchange.close();
                }
            } else {
                exchange.sendResponseHeaders(405, -1);
                exchange.close();
            }
        }
    }
    
    static class StaticFileHandler implements HttpHandler {
        @Override
        public void handle(HttpExchange exchange) throws IOException {
            String path = exchange.getRequestURI().getPath();
            
            // Map paths to files
            if (path.equals("/") || path.equals("/login.html")) {
                serveFile(exchange, "login.html", "text/html");
            } else if (path.equals("/index.html")) {
                serveFile(exchange, "index.html", "text/html");
            } else if (path.equals("/results.html")) {
                serveFile(exchange, "results.html", "text/html");
            } else {
                exchange.sendResponseHeaders(404, -1);
                exchange.close();
            }
        }
        
        private void serveFile(HttpExchange exchange, String filename, String contentType) throws IOException {
            try {
                File file = new File(filename);
                if (!file.exists()) {
                    exchange.sendResponseHeaders(404, -1);
                    exchange.close();
                    return;
                }
                
                byte[] content = new byte[(int) file.length()];
                FileInputStream fis = new FileInputStream(file);
                fis.read(content);
                fis.close();
                
                exchange.getResponseHeaders().set("Content-Type", contentType);
                exchange.sendResponseHeaders(200, content.length);
                OutputStream os = exchange.getResponseBody();
                os.write(content);
                os.close();
            } catch (IOException e) {
                exchange.sendResponseHeaders(500, -1);
                exchange.close();
            }
        }
    }
    
    private static Feedback parseJsonToFeedback(String json) {
        // Simple JSON parsing (without external libraries)
        String name = extractValue(json, "name");
        String email = extractValue(json, "email");
        String course = extractValue(json, "course");
        String rating = extractValue(json, "rating");
        String feedback = extractValue(json, "feedback");
        
        return new Feedback(name, email, course, rating, feedback);
    }
    
    private static String extractValue(String json, String key) {
        // Simple JSON value extraction
        String searchKey = "\"" + key + "\":";
        int startIndex = json.indexOf(searchKey);
        if (startIndex == -1) {
            return "";
        }
        startIndex += searchKey.length();
        
        // Skip whitespace
        while (startIndex < json.length() && Character.isWhitespace(json.charAt(startIndex))) {
            startIndex++;
        }
        
        // Extract value
        if (startIndex < json.length() && json.charAt(startIndex) == '"') {
            // String value
            startIndex++;
            int endIndex = json.indexOf('"', startIndex);
            if (endIndex == -1) {
                return "";
            }
            return json.substring(startIndex, endIndex);
        } else {
            // Non-string value (not used in our case)
            int endIndex = json.indexOf(',', startIndex);
            if (endIndex == -1) {
                endIndex = json.indexOf('}', startIndex);
            }
            if (endIndex == -1) {
                return "";
            }
            return json.substring(startIndex, endIndex).trim();
        }
    }
    
    private static void setCorsHeaders(HttpExchange exchange) {
        exchange.getResponseHeaders().set("Access-Control-Allow-Origin", "*");
        exchange.getResponseHeaders().set("Access-Control-Allow-Methods", "GET, POST, OPTIONS, DELETE");
        exchange.getResponseHeaders().set("Access-Control-Allow-Headers", "Content-Type");
    }

    static class ClearDataHandler implements HttpHandler {
        @Override
        public void handle(HttpExchange exchange) throws IOException {
            // Enable CORS
            setCorsHeaders(exchange);
            
            if ("OPTIONS".equals(exchange.getRequestMethod())) {
                exchange.sendResponseHeaders(200, -1);
                return;
            }
            
            if ("POST".equals(exchange.getRequestMethod())) {
                try {
                    // Clear all data
                    feedbacks.clear();
                    ratingCounts.clear();
                    subjectCounts.clear();
                    
                    // Reinitialize rating counts
                    ratingCounts.put("Excellent", 0);
                    ratingCounts.put("Good", 0);
                    ratingCounts.put("Average", 0);
                    ratingCounts.put("Poor", 0);
                    
                    String response = "{\"status\":\"success\",\"message\":\"All feedback data cleared successfully\"}";
                    exchange.sendResponseHeaders(200, response.length());
                    OutputStream os = exchange.getResponseBody();
                    os.write(response.getBytes(StandardCharsets.UTF_8));
                    os.close();
                    
                    System.out.println("All feedback data cleared");
                } catch (Exception e) {
                    String error = "{\"status\":\"error\",\"message\":\"" + e.getMessage() + "\"}";
                    exchange.sendResponseHeaders(500, error.length());
                    OutputStream os = exchange.getResponseBody();
                    os.write(error.getBytes(StandardCharsets.UTF_8));
                    os.close();
                }
            } else {
                exchange.sendResponseHeaders(405, -1); // Method not allowed
                exchange.close();
            }
        }
    }
}




