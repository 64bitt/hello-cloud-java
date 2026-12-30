import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;

import java.io.IOException;
import java.io.OutputStream;
import java.net.InetAddress;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * A small web server that reports which machine it is running on.
 * The same code runs on the local VM and on AWS; only the output differs.
 *
 * Usage: java HelloCloud [port] [location name]
 */
public class HelloCloud {

    private static final int DEFAULT_PORT = 8088;
    private static final AtomicInteger visits = new AtomicInteger();

    public static void main(String[] args) throws IOException {
        int port = args.length > 0 ? Integer.parseInt(args[0]) : DEFAULT_PORT;
        String location = args.length > 1 ? args[1] : "Unknown location";

        // Print the details once, so the terminal also shows where we are.
        System.out.println(describeMachine(location));

        HttpServer server = HttpServer.create(new InetSocketAddress(port), 0);
        server.createContext("/", exchange -> handle(exchange, location));
        server.start();
        System.out.println("Listening on port " + port + " (Ctrl+C to stop)");
    }

    private static void handle(HttpExchange exchange, String location) throws IOException {
        // Browsers also ask for /favicon.ico; do not count that as a visit.
        if (!exchange.getRequestURI().getPath().equals("/")) {
            exchange.sendResponseHeaders(404, -1);
            exchange.close();
            return;
        }
        String text = describeMachine(location)
                + "Visits    : " + visits.incrementAndGet() + "\n";
        byte[] body = text.getBytes(StandardCharsets.UTF_8);
        exchange.getResponseHeaders().set("Content-Type", "text/plain; charset=utf-8");
        exchange.sendResponseHeaders(200, body.length);
        try (OutputStream out = exchange.getResponseBody()) {
            out.write(body);
        }
    }

    private static String describeMachine(String location) {
        return "Hello Ostim, from the cloud!\n"
                + "Location  : " + location + "\n"
                + "Hostname  : " + hostname() + "\n"
                + "OS        : " + System.getProperty("os.name") + " "
                + System.getProperty("os.version") + "\n"
                + "CPU       : " + System.getProperty("os.arch") + ", "
                + Runtime.getRuntime().availableProcessors() + " core(s)\n"
                + "Java      : " + System.getProperty("java.version") + " ("
                + System.getProperty("java.vendor") + ")\n"
                + "Time      : " + ZonedDateTime.now().format(DateTimeFormatter.RFC_1123_DATE_TIME) + "\n";
    }

    private static String hostname() {
        try {
            return InetAddress.getLocalHost().getHostName();
        } catch (IOException e) {
            return "unknown";
        }
    }
}
