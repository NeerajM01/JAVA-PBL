package electricity.web;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;
import electricity.exception.InvalidInputException;
import electricity.model.Appliance;
import electricity.model.ConnectionType;
import electricity.service.ApplianceFactory;
import electricity.service.UsageCalculator;

import java.io.IOException;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Map;

/**
 * Handles browser requests:
 *   GET  /  -> show the form
 *   POST /  -> read the form, calculate, show the result
 */
public class CalculatorHandler implements HttpHandler {

    @Override
    public void handle(HttpExchange exchange) throws IOException {
        String path = exchange.getRequestURI().getPath();
        String method = exchange.getRequestMethod();

        if (!path.equals("/")) {
            sendHtml(exchange, 404, "<h1>404 - Page not found</h1>");
        } else if (method.equals("GET")) {
            sendHtml(exchange, 200, PageBuilder.buildPage(null, null, null));
        } else if (method.equals("POST")) {
            handleCalculate(exchange);
        } else {
            sendHtml(exchange, 405, "<h1>405 - Method not allowed</h1>");
        }
    }

    private void handleCalculate(HttpExchange exchange) throws IOException {
        String body = new String(exchange.getRequestBody().readAllBytes(), StandardCharsets.UTF_8);
        Map<String, List<String>> form = FormParser.parse(body);

        UsageCalculator calculator = null;
        String errorMessage = null;

        try {
            calculator = buildCalculator(form);
        } catch (InvalidInputException e) {
            errorMessage = e.getMessage();
        }

        sendHtml(exchange, 200, PageBuilder.buildPage(form, errorMessage, calculator));
    }

    private UsageCalculator buildCalculator(Map<String, List<String>> form)
            throws InvalidInputException {

        int days = parseWholeNumber("Days in month", valueAt(form.get("days"), 0));
        ConnectionType connection = ConnectionType.fromText(valueAt(form.get("connection"), 0));
        String rateField = (connection == ConnectionType.DOMESTIC) ? "rateDomestic" : "rateCommercial";
        double rate = parseNumber(connection.getLabel() + " rate per unit",
                valueAt(form.get(rateField), 0));

        List<String> types = form.get("type");
        List<String> names = form.get("name");
        List<String> wattsList = form.get("watts");
        List<String> hoursList = form.get("hours");
        List<String> quantities = form.get("quantity");
        List<String> loads = form.get("load");

        UsageCalculator calculator = new UsageCalculator();

        if (types != null) {
            for (int i = 0; i < types.size(); i++) {
                String name = valueAt(names, i);
                String wattsText = valueAt(wattsList, i);

                if (name.isEmpty() && wattsText.isEmpty()) {
                    continue;
                }

                try {
                    double watts = parseNumber("Power (watts)", wattsText);
                    double hours = parseNumber("Hours per day", valueAt(hoursList, i));
                    int quantity = parseWholeNumber("Quantity", valueAt(quantities, i));

                    double load = 100;
                    if (types.get(i).equals(ApplianceFactory.CUSTOM)) {
                        load = parseNumber("Load factor (%)", valueAt(loads, i));
                    }

                    Appliance appliance = ApplianceFactory.createAppliance(
                            types.get(i), name, watts, hours, quantity, load);
                    calculator.addAppliance(appliance);
                } catch (InvalidInputException e) {
                    throw new InvalidInputException("Row " + (i + 1) + ": " + e.getMessage());
                }
            }
        }

        calculator.calculate(days, connection, rate);
        return calculator;
    }

    private String valueAt(List<String> list, int i) {
        if (list == null || i >= list.size()) {
            return "";
        }
        return list.get(i).trim();
    }

    private double parseNumber(String label, String text) throws InvalidInputException {
        try {
            return Double.parseDouble(text);
        } catch (NumberFormatException e) {
            throw new InvalidInputException(label + " must be a number.");
        }
    }

    private int parseWholeNumber(String label, String text) throws InvalidInputException {
        try {
            return Integer.parseInt(text);
        } catch (NumberFormatException e) {
            throw new InvalidInputException(label + " must be a whole number.");
        }
    }

    private void sendHtml(HttpExchange exchange, int status, String html) throws IOException {
        byte[] bytes = html.getBytes(StandardCharsets.UTF_8);
        exchange.getResponseHeaders().set("Content-Type", "text/html; charset=UTF-8");
        exchange.sendResponseHeaders(status, bytes.length);
        try (OutputStream out = exchange.getResponseBody()) {
            out.write(bytes);
        }
    }
}
