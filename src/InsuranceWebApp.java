import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;
import com.sun.net.httpserver.HttpServer;

import dao.InsuranceDAO;
import model.Policy;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class InsuranceWebApp {

    public static void main(String[] args) throws IOException {
        int port = 8080;
        HttpServer server = HttpServer.create(new InetSocketAddress(port), 0);

        server.createContext("/", new StaticFileHandler());
        server.createContext("/api/policies", new PoliciesHandler());
        server.createContext("/api/buy", new BuyHandler());
        server.createContext("/api/premium", new PremiumHandler());
        server.createContext("/api/claim", new ClaimHandler());
        server.createContext("/api/status", new StatusHandler());

        server.setExecutor(null);
        server.start();
        System.out.println("Web Server successfully started on http://localhost:" + port);
    }

    private static String extractValue(String json, String key) {
        String pattern = "\"" + key + "\"\\s*:\\s*\"?([^\",}]+)";
        Matcher m = Pattern.compile(pattern).matcher(json);
        if (m.find()) return m.group(1).trim();
        return "0";
    }

    private static String readBody(InputStream is) throws IOException {
        ByteArrayOutputStream buffer = new ByteArrayOutputStream();
        int nRead;
        byte[] data = new byte[1024];
        while ((nRead = is.read(data, 0, data.length)) != -1) {
            buffer.write(data, 0, nRead);
        }
        buffer.flush();
        return new String(buffer.toByteArray(), "UTF-8");
    }

    private static void sendResponse(HttpExchange exchange, int statusCode, String response) throws IOException {
        exchange.getResponseHeaders().set("Content-Type", "application/json");
        exchange.getResponseHeaders().set("Access-Control-Allow-Origin", "*");
        byte[] bytes = response.getBytes("UTF-8");
        exchange.sendResponseHeaders(statusCode, bytes.length);
        OutputStream os = exchange.getResponseBody();
        os.write(bytes);
        os.close();
    }

    static class StaticFileHandler implements HttpHandler {
        @Override
        public void handle(HttpExchange exchange) throws IOException {
            String path = exchange.getRequestURI().getPath();
            if (path.equals("/")) {
                path = "/index.html";
            }
            File file = new File("src/public" + path);
            if (!file.exists()) {
                file = new File("public" + path); // fallback
            }
            
            if (file.exists() && !file.isDirectory()) {
                if (path.endsWith(".css")) exchange.getResponseHeaders().set("Content-Type", "text/css");
                else if (path.endsWith(".js")) exchange.getResponseHeaders().set("Content-Type", "application/javascript");
                else exchange.getResponseHeaders().set("Content-Type", "text/html");
                
                exchange.sendResponseHeaders(200, file.length());
                try (OutputStream os = exchange.getResponseBody(); FileInputStream fs = new FileInputStream(file)) {
                    byte[] buffer = new byte[1024];
                    int count;
                    while ((count = fs.read(buffer)) != -1) {
                        os.write(buffer, 0, count);
                    }
                }
            } else {
                String response = "404 Not Found";
                exchange.sendResponseHeaders(404, response.length());
                try (OutputStream os = exchange.getResponseBody()) {
                    os.write(response.getBytes());
                }
            }
        }
    }

    static class PoliciesHandler implements HttpHandler {
        @Override
        public void handle(HttpExchange exchange) throws IOException {
            try {
                if ("GET".equals(exchange.getRequestMethod())) {
                    InsuranceDAO dao = new InsuranceDAO();
                    List<Policy> policies = dao.getAllPolicies();
                    StringBuilder json = new StringBuilder("[");
                    for (int i = 0; i < policies.size(); i++) {
                        Policy p = policies.get(i);
                        json.append("{")
                                .append("\"id\":").append(p.getId()).append(",")
                                .append("\"name\":\"").append(p.getName()).append("\",")
                                .append("\"type\":\"").append(p.getType()).append("\",")
                                .append("\"premiumAmount\":").append(p.getPremiumAmount())
                                .append("}");
                        if (i < policies.size() - 1) json.append(",");
                    }
                    json.append("]");
                    sendResponse(exchange, 200, json.toString());
                } else {
                    sendResponse(exchange, 405, "{\"error\": \"Method not allowed\"}");
                }
            } catch (Exception e) {
                e.printStackTrace();
                sendResponse(exchange, 500, "{\"error\": \"Internal server error\"}");
            }
        }
    }

    static class BuyHandler implements HttpHandler {
        @Override
        public void handle(HttpExchange exchange) throws IOException {
            try {
                if ("POST".equals(exchange.getRequestMethod())) {
                    String body = readBody(exchange.getRequestBody());
                    int custId = Integer.parseInt(extractValue(body, "customerId"));
                    int polId = Integer.parseInt(extractValue(body, "policyId"));
                    new InsuranceDAO().buyPolicy(custId, polId);
                    sendResponse(exchange, 200, "{\"status\":\"success\", \"message\":\"Policy purchased successfully.\"}");
                }
            } catch (Exception e) {
                 e.printStackTrace();
                 sendResponse(exchange, 500, "{\"error\": \"Invalid input or server error\"}");
            }
        }
    }

    static class PremiumHandler implements HttpHandler {
        @Override
        public void handle(HttpExchange exchange) throws IOException {
            try {
                if ("POST".equals(exchange.getRequestMethod())) {
                    String body = readBody(exchange.getRequestBody());
                    int cpId = Integer.parseInt(extractValue(body, "customerPolicyId"));
                    double amount = Double.parseDouble(extractValue(body, "amount"));
                    new InsuranceDAO().payPremium(cpId, amount);
                    sendResponse(exchange, 200, "{\"status\":\"success\", \"message\":\"Premium paid successfully.\"}");
                }
            } catch(Exception e) {
                e.printStackTrace();
                sendResponse(exchange, 500, "{\"error\": \"Invalid input or server error\"}");
            }
        }
    }

    static class ClaimHandler implements HttpHandler {
        @Override
        public void handle(HttpExchange exchange) throws IOException {
            try {
                if ("POST".equals(exchange.getRequestMethod())) {
                    String body = readBody(exchange.getRequestBody());
                    int cpId = Integer.parseInt(extractValue(body, "customerPolicyId"));
                    double amount = Double.parseDouble(extractValue(body, "claimAmount"));
                    new InsuranceDAO().fileClaim(cpId, amount);
                    sendResponse(exchange, 200, "{\"status\":\"success\", \"message\":\"Claim filed successfully.\"}");
                }
            } catch(Exception e) {
                e.printStackTrace();
                sendResponse(exchange, 500, "{\"error\": \"Invalid input or server error\"}");
            }
        }
    }

    static class StatusHandler implements HttpHandler {
        @Override
        public void handle(HttpExchange exchange) throws IOException {
             try {
                String claimIdStr = "0";
                if ("GET".equals(exchange.getRequestMethod())) {
                    String query = exchange.getRequestURI().getQuery();
                    if (query != null && query.contains("id=")) {
                        String[] parts = query.split("id=");
                        if (parts.length > 1) {
                            claimIdStr = parts[1].split("&")[0];
                        }
                    }
                } else if ("POST".equals(exchange.getRequestMethod())) {
                    String body = readBody(exchange.getRequestBody());
                    claimIdStr = extractValue(body, "claimId");
                }
                int claimId = Integer.parseInt(claimIdStr);
                String status = new InsuranceDAO().getClaimStatus(claimId);
                sendResponse(exchange, 200, "{\"status\":\"" + status + "\"}");
             } catch(Exception e) {
                 e.printStackTrace();
                 sendResponse(exchange, 500, "{\"error\": \"Invalid input or server error\"}");
             }
        }
    }
}
