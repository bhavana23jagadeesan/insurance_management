import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;
import com.sun.net.httpserver.HttpServer;

import dao.InsuranceDAO;
import model.Policy;
import service.EmailService;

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
        server.createContext("/api/premium-status", new PremiumStatusHandler());
        server.createContext("/api/claim", new ClaimHandler());
        server.createContext("/api/status", new StatusHandler());
        server.createContext("/api/approve-claim", new ApproveClaimHandler());
        server.createContext("/api/my-policies", new MyPoliciesHandler());
        server.createContext("/api/login", new LoginHandler());
        server.createContext("/api/register", new RegisterHandler());
        server.createContext("/api/admin/claims", new AdminClaimsHandler());
        server.createContext("/api/admin/customers", new AdminCustomersHandler());

        server.setExecutor(null);
        server.start();
        System.out.println("Web Server successfully started on http://localhost:" + port);
    }

    private static String extractValue(String json, String key) {
        String pattern = "\"" + key + "\"\\s*:\\s*\"?([^\",}]*)\"?";
        Matcher m = Pattern.compile(pattern).matcher(json);
        if (m.find()) return m.group(1).trim();
        return "";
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
                                .append("\"premiumAmount\":").append(p.getPremiumAmount()).append(",")
                                .append("\"maxClaimAmount\":").append(p.getMaxClaimAmount())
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
                    
                    InsuranceDAO dao = new InsuranceDAO();
                    if (!dao.isUserEligible(custId)) {
                        sendResponse(exchange, 400, "{\"error\": \"Ineligible to purchase policies due to age or health criteria.\"}");
                        return;
                    }
                    
                    int cpId = dao.buyPolicy(custId, polId);
                    if (cpId != -1) {
                        // Send Email Notification
                        String customerEmail = dao.getCustomerEmailById(custId);
                        String customerName = dao.getCustomerNameById(custId);
                        String policyName = dao.getPolicyNameById(polId);
                        if (customerEmail != null) {
                            EmailService.sendPolicyPurchaseNotification(customerEmail, customerName, cpId, policyName);
                        }
                        sendResponse(exchange, 200, "{\"status\":\"success\", \"message\":\"Policy purchased! Your Customer Policy ID is " + cpId + "\"}");
                    } else {
                        sendResponse(exchange, 400, "{\"error\": \"Could not purchase policy.\"}");
                    }
                }
            } catch(Exception e) {
                e.printStackTrace();
                String msg = e.getMessage() != null ? e.getMessage().replace("\"", "\\\"").replace("\n", " ").replace("\r", " ") : "Invalid input";
                sendResponse(exchange, 400, "{\"error\": \"" + msg + "\"}");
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
                    InsuranceDAO dao = new InsuranceDAO();
                    dao.payPremium(cpId, amount);
                    String status = dao.getPremiumStatus(cpId);
                    
                    // Send Email Notification
                    String customerEmail = dao.getCustomerEmailByCPId(cpId);
                    String customerName = dao.getCustomerNameByCPId(cpId);
                    if (customerEmail != null) {
                        EmailService.sendPremiumPaymentNotification(customerEmail, customerName, cpId, amount, status);
                    }
                    
                    sendResponse(exchange, 200, "{\"status\":\"success\", \"message\":\"Premium paid successfully.\", \"paymentStatus\":" + status + "}");
                }
            } catch(Exception e) {
                e.printStackTrace();
                String msg = e.getMessage() != null ? e.getMessage().replace("\"", "\\\"") : "Invalid input";
                sendResponse(exchange, 400, "{\"error\": \"" + msg + "\"}");
            }
        }
    }

    static class PremiumStatusHandler implements HttpHandler {
        @Override
        public void handle(HttpExchange exchange) throws IOException {
            try {
                if ("GET".equals(exchange.getRequestMethod())) {
                    String query = exchange.getRequestURI().getQuery();
                    int cpId = Integer.parseInt(query.split("cpId=")[1].split("&")[0]);
                    String status = new InsuranceDAO().getPremiumStatus(cpId);
                    sendResponse(exchange, 200, status);
                } else {
                    sendResponse(exchange, 405, "{\"error\": \"Method not allowed\"}");
                }
            } catch (Exception e) {
                e.printStackTrace();
                sendResponse(exchange, 400, "{\"error\": \"" + e.getMessage() + "\"}");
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
                    InsuranceDAO dao = new InsuranceDAO();
                    int claimId = dao.fileClaim(cpId, amount);
                    if (claimId != -1) {
                        // Send Email Notification
                        String customerEmail = dao.getCustomerEmailByCPId(cpId);
                        if (customerEmail != null) {
                            EmailService.sendClaimFiledNotification(customerEmail, claimId, amount);
                        }
                        sendResponse(exchange, 200, "{\"status\":\"success\", \"message\":\"Claim filed! Your Claim ID is " + claimId + "\"}");
                    } else {
                        sendResponse(exchange, 400, "{\"error\": \"Could not file claim.\"}");
                    }
                }
            } catch(Exception e) {
                e.printStackTrace();
                String msg = e.getMessage() != null ? e.getMessage().replace("\"", "\\\"") : "Invalid input";
                sendResponse(exchange, 400, "{\"error\": \"" + msg + "\"}");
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
                 String msg = e.getMessage() != null ? e.getMessage().replace("\"", "\\\"") : "Invalid input";
                 sendResponse(exchange, 400, "{\"error\": \"" + msg + "\"}");
             }
        }
    }

    static class ApproveClaimHandler implements HttpHandler {
        @Override
        public void handle(HttpExchange exchange) throws IOException {
            try {
                if ("POST".equals(exchange.getRequestMethod())) {
                    String body = readBody(exchange.getRequestBody());
                    int claimId = Integer.parseInt(extractValue(body, "claimId"));
                    InsuranceDAO dao = new InsuranceDAO();
                    dao.updateClaimStatus(claimId, "APPROVED");
                    
                    // Send Email Notification
                    String customerEmail = dao.getCustomerEmailByClaimId(claimId);
                    if (customerEmail != null) {
                        EmailService.sendClaimNotification(customerEmail, claimId, "APPROVED");
                    }
                    
                    sendResponse(exchange, 200, "{\"status\":\"success\", \"message\":\"Claim ID " + claimId + " has been APPROVED and email sent.\"}");
                } else {
                    sendResponse(exchange, 405, "{\"error\": \"Method not allowed\"}");
                }
            } catch (Exception e) {
                e.printStackTrace();
                String msg = e.getMessage() != null ? e.getMessage().replace("\"", "\\\"") : "Invalid input";
                sendResponse(exchange, 400, "{\"error\": \"" + msg + "\"}");
            }
        }
    }

    static class LoginHandler implements HttpHandler {
        @Override
        public void handle(HttpExchange exchange) throws IOException {
             try {
                 if ("POST".equals(exchange.getRequestMethod())) {
                     String body = readBody(exchange.getRequestBody());
                     String user = extractValue(body, "username");
                     String pass = extractValue(body, "password");
                     String authData = new InsuranceDAO().authenticate(user, pass);
                     if (authData != null) {
                         String[] parts = authData.split(",");
                         String customerId = parts[0];
                         String role = parts[1];
                         String name = parts[2];
                         String email = parts[4];
                          
                         // Send Login Notification
                         String username = parts[8];
                         String password = parts[5];
                         EmailService.sendLoginNotification(email, name, username, password);
                          
                         sendResponse(exchange, 200, "{\"status\":\"success\", \"customerId\":" + customerId + 
                                      ", \"role\":\"" + role + "\", \"name\":\"" + name + 
                                      "\", \"isEligible\":" + parts[3] + ", \"email\":\"" + email + 
                                      "\", \"password\":\"" + parts[5] + "\", \"age\":" + parts[6] + 
                                      ", \"disease\":\"" + parts[7] + "\", \"username\":\"" + parts[8] + "\"}");
                     } else {
                         sendResponse(exchange, 401, "{\"status\":\"error\", \"message\":\"Invalid credentials\"}");
                     }
                 }
             } catch(Exception e) {
                 e.printStackTrace();
                 String msg = e.getMessage() != null ? e.getMessage().replace("\"", "\\\"") : "Invalid input";
                 sendResponse(exchange, 400, "{\"error\": \"" + msg + "\"}");
             }
        }
    }

    static class AdminClaimsHandler implements HttpHandler {
        @Override
        public void handle(HttpExchange exchange) throws IOException {
            try {
                if ("GET".equals(exchange.getRequestMethod())) {
                    List<String> claims = new InsuranceDAO().getAllClaims();
                    sendResponse(exchange, 200, "[" + String.join(",", claims) + "]");
                } else {
                    sendResponse(exchange, 405, "{\"error\": \"Method not allowed\"}");
                }
            } catch (Exception e) {
                e.printStackTrace();
                sendResponse(exchange, 500, "{\"error\": \"Internal server error\"}");
            }
        }
    }

    static class AdminCustomersHandler implements HttpHandler {
        @Override
        public void handle(HttpExchange exchange) throws IOException {
            try {
                if ("GET".equals(exchange.getRequestMethod())) {
                    List<String> customers = new InsuranceDAO().getAllCustomers();
                    sendResponse(exchange, 200, "[" + String.join(",", customers) + "]");
                } else {
                    sendResponse(exchange, 405, "{\"error\": \"Method not allowed\"}");
                }
            } catch (Exception e) {
                e.printStackTrace();
                sendResponse(exchange, 500, "{\"error\": \"Internal server error\"}");
            }
        }
    }

    static class MyPoliciesHandler implements HttpHandler {
        @Override
        public void handle(HttpExchange exchange) throws IOException {
            try {
                if ("GET".equals(exchange.getRequestMethod())) {
                    String query = exchange.getRequestURI().getQuery();
                    int custId = Integer.parseInt(query.split("custId=")[1].split("&")[0]);
                    List<String> policies = new InsuranceDAO().getCustomerPolicies(custId);
                    sendResponse(exchange, 200, "[" + String.join(",", policies) + "]");
                } else {
                    sendResponse(exchange, 405, "{\"error\": \"Method not allowed\"}");
                }
            } catch (Exception e) {
                e.printStackTrace();
                sendResponse(exchange, 500, "{\"error\": \"Internal server error\"}");
            }
        }
    }

    static class RegisterHandler implements HttpHandler {
        @Override
        public void handle(HttpExchange exchange) throws IOException {
             try {
                 if ("POST".equals(exchange.getRequestMethod())) {
                     String body = readBody(exchange.getRequestBody());
                     String name = extractValue(body, "name");
                     String email = extractValue(body, "email");
                     String user = extractValue(body, "username");
                     String pass = extractValue(body, "password");
                     String ageStr = extractValue(body, "age");
                     int age = ageStr.isEmpty() ? 0 : Integer.parseInt(ageStr);
                     String disease = extractValue(body, "disease");
                     if (disease.isEmpty()) disease = "None";
                     String result = new InsuranceDAO().registerCustomer(name, email, user, pass, age, disease);
                     if ("SUCCESS".equals(result)) {
                         // Send Welcome Email
                         EmailService.sendRegistrationNotification(email, name, user, pass);
                         sendResponse(exchange, 200, "{\"status\":\"success\", \"message\":\"Registered successfully.\", \"email\":\"" + email + "\", \"username\":\"" + user + "\", \"password\":\"" + pass + "\"}");
                     } else {
                         sendResponse(exchange, 400, "{\"status\":\"error\", \"message\":\"" + result + "\"}");
                     }
                 }
             } catch(Exception e) {
                 e.printStackTrace();
                 String msg = e.getMessage() != null ? e.getMessage().replace("\"", "\\\"") : "Invalid input";
                 sendResponse(exchange, 400, "{\"error\": \"" + msg + "\"}");
             }
        }
    }
}
