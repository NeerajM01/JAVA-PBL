package electricity.web;

import electricity.model.Appliance;
import electricity.model.ConnectionType;
import electricity.service.ApplianceFactory;
import electricity.service.UsageCalculator;

import java.util.List;
import java.util.Map;

/**
 * Builds the HTML page as a String. Nothing here is about electricity maths;
 * it only turns objects into HTML.
 */
public class PageBuilder {

    private static final String[][] SAMPLE_ROWS = {
        {"Fan", "Bedroom fan", "75", "8", "2", ""},
        {"Light", "LED bulbs", "9", "6", "5", ""},
        {"Refrigerator", "Kitchen fridge", "150", "24", "1", ""},
        {"Television", "Living room TV", "100", "4", "1", ""},
        {"Air Conditioner", "Bedroom AC", "1500", "6", "1", ""},
        {"Custom", "Laptop", "65", "5", "1", "60"}
    };

    private static final String STYLE =
        "<style>"
        + "body{font-family:Segoe UI,Arial,sans-serif;background:#f4f6f8;margin:0;color:#222}"
        + ".wrap{max-width:960px;margin:0 auto;padding:24px 16px}"
        + "h1{margin-bottom:4px}.sub{color:#555;margin-top:0}"
        + "form,.result{background:#fff;border-radius:10px;padding:20px;margin-top:16px;"
        + "box-shadow:0 1px 4px rgba(0,0,0,.1)}"
        + ".settings{display:flex;gap:24px;flex-wrap:wrap;margin-bottom:16px}"
        + ".settings label{font-weight:600}"
        + ".conn{border:1px solid #ccc;border-radius:8px;padding:10px 14px;min-width:200px}"
        + ".conn.active{border-color:#1a73e8;background:#eef4ff}"
        + ".conn.inactive input[type=number]{opacity:.5}"
        + ".conn .radio{font-weight:600;display:block;margin-bottom:6px;cursor:pointer}"
        + ".conn .rate{font-weight:400;font-size:14px}"
        + "input[readonly]{background:#eee;color:#888}"
        + "table{width:100%;border-collapse:collapse}"
        + "th,td{text-align:left;padding:6px 8px;border-bottom:1px solid #e5e5e5}"
        + "th{background:#fafafa;font-size:14px}"
        + "input,select{padding:6px;border:1px solid #bbb;border-radius:6px;font-size:14px;max-width:100%}"
        + "td input[name=name]{width:150px}td input[type=number]{width:90px}"
        + "button{padding:8px 14px;border-radius:6px;border:1px solid #888;background:#fff;"
        + "cursor:pointer;font-size:14px;margin-top:12px;margin-right:8px}"
        + "button.primary{background:#1a73e8;border-color:#1a73e8;color:#fff}"
        + "button.remove{margin:0;border-color:#d33;color:#d33}"
        + ".hint{color:#666;font-size:13px}"
        + ".error{background:#fdecea;color:#b3261e;border-left:4px solid #b3261e;"
        + "padding:12px 16px;border-radius:6px;margin-top:16px;font-weight:600}"
        + ".cards{display:flex;gap:12px;flex-wrap:wrap;margin-bottom:16px}"
        + ".card{flex:1;min-width:180px;background:#eef4ff;border-radius:8px;padding:12px 16px}"
        + ".card span{display:block;font-size:13px;color:#555}"
        + ".card strong{font-size:22px}"
        + "tfoot td{font-weight:700;background:#fafafa}"
        + "</style>";

    private static final String SCRIPT =
        "<script>"
        + "function addRow(){"
        + "var t=document.getElementById('rowTemplate');"
        + "document.getElementById('rows').appendChild(t.content.cloneNode(true));}"
        + "function updateConn(){"
        + "var domestic=document.getElementById('connDomestic').checked;"
        + "setBox('boxDomestic',domestic);setBox('boxCommercial',!domestic);}"
        + "function setBox(id,on){var b=document.getElementById(id);"
        + "b.className='conn '+(on?'active':'inactive');}"
        + "function typeChanged(sel){"
        + "var load=sel.closest('tr').querySelector('input[name=load]');"
        + "var custom=(sel.value==='Custom');"
        + "load.readOnly=!custom;"
        + "load.placeholder=custom?'1-100':'auto';"
        + "if(!custom){load.value='';}else if(load.value===''){load.value='100';}}"
        + "updateConn();"
        + "</script>";

    public static String buildPage(Map<String, List<String>> form, String error,
                                   UsageCalculator calc) {
        StringBuilder sb = new StringBuilder();
        sb.append("<!DOCTYPE html><html lang=\"en\"><head><meta charset=\"UTF-8\">");
        sb.append("<meta name=\"viewport\" content=\"width=device-width, initial-scale=1\">");
        sb.append("<title>Electricity Usage Calculator</title>");
        sb.append(STYLE);
        sb.append("</head><body><div class=\"wrap\">");
        sb.append("<h1>&#9889; Monthly Electricity Usage Calculator</h1>");
        sb.append("<p class=\"sub\">Add your appliances and how long each runs per day. ");
        sb.append("You get the monthly units (kWh) and an estimated bill.</p>");

        sb.append(formSection(form));

        if (error != null) {
            sb.append("<div class=\"error\">").append(esc(error)).append("</div>");
        }
        if (calc != null) {
            sb.append(resultSection(calc));
        }

        sb.append("</div>").append(SCRIPT).append("</body></html>");
        return sb.toString();
    }

    private static String formSection(Map<String, List<String>> form) {
        String days = "30";
        String rateDomestic = fmt(ConnectionType.DOMESTIC.getDefaultRate());
        String rateCommercial = fmt(ConnectionType.COMMERCIAL.getDefaultRate());
        String connection = ConnectionType.DOMESTIC.name();
        if (form != null) {
            days = firstOf(form.get("days"), days);
            rateDomestic = firstOf(form.get("rateDomestic"), rateDomestic);
            rateCommercial = firstOf(form.get("rateCommercial"), rateCommercial);
            connection = firstOf(form.get("connection"), connection);
        }

        StringBuilder sb = new StringBuilder();
        sb.append("<form method=\"post\" action=\"/\">");
        sb.append("<div class=\"settings\">");
        sb.append("<label>Days in month<br><input name=\"days\" type=\"number\" value=\"")
          .append(esc(days)).append("\"></label>");
        sb.append(connectionBox(ConnectionType.DOMESTIC, "boxDomestic", "connDomestic",
                "rateDomestic", rateDomestic, connection));
        sb.append(connectionBox(ConnectionType.COMMERCIAL, "boxCommercial", "connCommercial",
                "rateCommercial", rateCommercial, connection));
        sb.append("</div>");

        sb.append("<table><thead><tr><th>Type</th><th>Name</th><th>Power (watts)</th>");
        sb.append("<th>Hours per day</th><th>Qty</th><th>Load factor (%)</th><th></th>");
        sb.append("</tr></thead><tbody id=\"rows\">");

        List<String> types = (form == null) ? null : form.get("type");
        if (types == null) {
            for (String[] r : SAMPLE_ROWS) {
                sb.append(rowHtml(r[0], r[1], r[2], r[3], r[4], r[5]));
            }
        } else {
            for (int i = 0; i < types.size(); i++) {
                sb.append(rowHtml(types.get(i),
                        valueAt(form.get("name"), i),
                        valueAt(form.get("watts"), i),
                        valueAt(form.get("hours"), i),
                        valueAt(form.get("quantity"), i),
                        valueAt(form.get("load"), i)));
            }
        }
        sb.append("</tbody></table>");

        sb.append("<template id=\"rowTemplate\">")
          .append(rowHtml("Light", "", "", "", "1", "")).append("</template>");

        sb.append("<button type=\"button\" onclick=\"addRow()\">+ Add appliance</button>");
        sb.append("<button type=\"submit\" class=\"primary\">Calculate</button>");
        sb.append("<p class=\"hint\">Find the watts on the appliance label. ");
        sb.append("A refrigerator always counts 24 hours a day, whatever you type. ");
        sb.append("Empty rows are ignored.</p>");
        sb.append("<p class=\"hint\"><b>Appliance not in the list?</b> Choose <b>Custom</b> as the type, ");
        sb.append("give it a name, and set its <b>load factor</b>: the average percentage of its ");
        sb.append("rated power it really draws (100 = full power the whole time it is on).</p>");
        sb.append("</form>");
        return sb.toString();
    }

    private static String connectionBox(ConnectionType type, String boxId, String radioId,
                                        String rateName, String rate, String selected) {
        boolean isSelected = type.name().equals(selected);
        StringBuilder sb = new StringBuilder();
        sb.append("<div class=\"conn\" id=\"").append(boxId).append("\">");
        sb.append("<label class=\"radio\"><input type=\"radio\" name=\"connection\" id=\"")
          .append(radioId).append("\" value=\"").append(type.name()).append("\"")
          .append(isSelected ? " checked" : "").append(" onchange=\"updateConn()\"> ")
          .append(esc(type.getLabel())).append("</label>");
        sb.append("<label class=\"rate\">Rate per unit (&#8377;)<br>")
          .append("<input name=\"").append(rateName).append("\" type=\"number\" step=\"any\" value=\"")
          .append(esc(rate)).append("\"></label>");
        sb.append("</div>");
        return sb.toString();
    }

    private static String rowHtml(String type, String name, String watts,
                                  String hours, String quantity, String load) {
        boolean custom = type.equals(ApplianceFactory.CUSTOM);
        StringBuilder sb = new StringBuilder();
        sb.append("<tr><td><select name=\"type\" onchange=\"typeChanged(this)\">");
        for (String t : ApplianceFactory.TYPES) {
            String selected = t.equals(type) ? " selected" : "";
            sb.append("<option").append(selected).append(">").append(esc(t)).append("</option>");
        }
        sb.append("</select></td>");
        sb.append("<td><input name=\"name\" placeholder=\"e.g. Hall fan\" value=\"")
          .append(esc(name)).append("\"></td>");
        sb.append("<td><input name=\"watts\" type=\"number\" step=\"any\" value=\"")
          .append(esc(watts)).append("\"></td>");
        sb.append("<td><input name=\"hours\" type=\"number\" step=\"any\" value=\"")
          .append(esc(hours)).append("\"></td>");
        sb.append("<td><input name=\"quantity\" type=\"number\" value=\"")
          .append(esc(quantity)).append("\"></td>");
        sb.append("<td><input name=\"load\" type=\"number\" step=\"any\" placeholder=\"")
          .append(custom ? "1-100" : "auto").append("\" value=\"")
          .append(esc(load)).append("\"").append(custom ? "" : " readonly").append("></td>");
        sb.append("<td><button type=\"button\" class=\"remove\" ")
          .append("onclick=\"this.closest('tr').remove()\">Remove</button></td></tr>");
        return sb.toString();
    }

    private static String resultSection(UsageCalculator calc) {
        int days = calc.getDays();
        double rate = calc.getRatePerUnit();
        Appliance top = calc.getHighestConsumer();

        StringBuilder sb = new StringBuilder();
        sb.append("<div class=\"result\"><h2>Your result (").append(days).append(" days)</h2>");
        sb.append("<div class=\"cards\">");
        sb.append(card("Connection (&#8377; " + fmt(rate) + " per unit)",
                esc(calc.getConnectionType().getLabel())));
        sb.append(card("Total usage", fmt(calc.getTotalUnits()) + " units"));
        sb.append(card("Estimated bill", "&#8377; " + fmt(calc.getTotalCost())));
        sb.append(card("Biggest consumer", esc(top.getName())));
        sb.append("</div>");

        sb.append("<table><thead><tr><th>Appliance</th><th>Type</th><th>Qty</th><th>Watts</th>");
        sb.append("<th>Hours/day</th><th>Load factor</th><th>Units/day</th>");
        sb.append("<th>Units/month</th><th>Cost (&#8377;)</th></tr></thead><tbody>");

        for (Appliance a : calc.getAppliances()) {
            double monthly = a.getMonthlyUnits(days);
            sb.append("<tr>");
            sb.append("<td>").append(esc(a.getName())).append("</td>");
            sb.append("<td>").append(esc(a.getTypeName())).append("</td>");
            sb.append("<td>").append(a.getQuantity()).append("</td>");
            sb.append("<td>").append(fmt(a.getWatts())).append("</td>");
            sb.append("<td>").append(fmt(a.getHoursPerDay())).append("</td>");
            sb.append("<td>").append(String.format("%.0f%%", a.getDutyCycle() * 100)).append("</td>");
            sb.append("<td>").append(fmt(a.getDailyUnits())).append("</td>");
            sb.append("<td>").append(fmt(monthly)).append("</td>");
            sb.append("<td>").append(fmt(monthly * rate)).append("</td>");
            sb.append("</tr>");
        }

        sb.append("</tbody><tfoot><tr><td colspan=\"7\">Total</td><td>")
          .append(fmt(calc.getTotalUnits())).append("</td><td>")
          .append(fmt(calc.getTotalCost())).append("</td></tr></tfoot></table>");
        sb.append("<p class=\"hint\">Units/day = watts &times; hours &times; quantity &times; ");
        sb.append("load factor &divide; 1000. Load factor is the average share of its rated power ");
        sb.append("an appliance really draws (an AC compressor, for example, cycles on and off). ");
        sb.append("These are rough classroom assumptions, so your real bill will differ.</p>");
        sb.append("</div>");
        return sb.toString();
    }

    private static String card(String label, String value) {
        return "<div class=\"card\"><span>" + label + "</span><strong>" + value + "</strong></div>";
    }

    private static String fmt(double value) { return String.format("%.2f", value); }

    private static String valueAt(List<String> list, int i) {
        if (list == null || i >= list.size()) return "";
        return list.get(i);
    }

    private static String firstOf(List<String> list, String fallback) {
        if (list == null || list.isEmpty()) return fallback;
        return list.get(0);
    }

    public static String esc(String text) {
        if (text == null) return "";
        return text.replace("&", "&amp;")
                   .replace("<", "&lt;")
                   .replace(">", "&gt;")
                   .replace("\"", "&quot;")
                   .replace("'", "&#39;");
    }
}
