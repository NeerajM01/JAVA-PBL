package electricity.web;

import com.sun.net.httpserver.HttpServer;

import java.io.IOException;
import java.net.InetAddress;
import java.net.InetSocketAddress;

/**
 * Starts the web server. Run this class, then open http://localhost:8080
 * (or give another port as the first argument, e.g. java electricity.web.Main 9090).
 */
public class Main {

    public static void main(String[] args) {
        int port = 8080;
        if (args.length > 0) {
            try {
                port = Integer.parseInt(args[0]);
            } catch (NumberFormatException e) {
                System.out.println("'" + args[0] + "' is not a valid port. Using 8080.");
            }
        }

        try {
            HttpServer server = HttpServer.create(
                    new InetSocketAddress(InetAddress.getLoopbackAddress(), port), 0);
            server.createContext("/", new CalculatorHandler());
            server.start();
            System.out.println("Server started. Open http://localhost:" + port + " in your browser.");
            System.out.println("Press Ctrl+C to stop.");
        } catch (IOException e) {
            System.out.println("Could not start the server on port " + port + ": " + e.getMessage());
            System.out.println("Is something else using that port? Try: java electricity.web.Main 9090");
        }
    }
}
