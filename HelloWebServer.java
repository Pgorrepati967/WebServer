import java.io.IOException;
import java.net.InetSocketAddress;
import com.sun.net.httpserver.HttpServer;
import com.sun.net.httpserver.HttpContext;
import java.io.OutputStream;
import java.time.LocalDate;
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;

public class HelloWebServer {
    public static void main(String[] args) throws Exception {
        HttpServer server = HttpServer.create(new InetSocketAddress(8000), 0);
        server.createContext("/", new MyHandler());
        server.setExecutor(null); // creates a default executor
        System.out.println("Hello Web Server Running...");
        server.start();
    }

    static class MyHandler implements HttpHandler {
        @Override
        public void handle(HttpExchange exchange) throws IOException {
            System.out.println("Server Received HTTP Request");

            // Get query parameters from the request URI
            String query = exchange.getRequestURI().getQuery();
            String course_value = "";
            String name_value = "";

            if (query != null) {
                String[] params = query.split("&");
                for (String param : params) {
                    String[] keyValue = param.split("=");
                    if (keyValue.length == 2) {
                        if (keyValue[0].equals("course")) {
                            course_value = keyValue[1];
                        } else if (keyValue[0].equals("name")) {
                            name_value = keyValue[1].replace("%20", " "); // Decode space for better readability
                        }
                    }
                }
            }

            // Prepare response with USERNAME and DATE
            String response = "Hello " + name_value + "! <br/> I hope you are having a great " + LocalDate.now();

            // Set response headers
            exchange.getResponseHeaders().add("Content-type", "text/html");
            exchange.sendResponseHeaders(200, response.getBytes().length);

            // Write response
            OutputStream os = exchange.getResponseBody();
            os.write(response.getBytes());
            os.close();
        }
    }
}

