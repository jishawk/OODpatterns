
package com.logger;

import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.nio.file.*;
import java.util.*;
import java.util.stream.Collectors;
import java.util.stream.Stream;

/**
 * Displays the contents of application.log in a formatted HTML page.
 * Supports optional query parameters:
 *   - limit: maximum lines to display (default 100)
 *   - q: filter substring, case-insensitive (default none)
 */
public class LogViewServlet extends HttpServlet {
    
    // Keep in sync with Logger.java location (user.dir/application.log)
    private Path resolveLogPath() {
        return Paths.get(System.getProperty("user.dir"), "application.log");
    }

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        Path logPath = resolveLogPath();

        int limit = parseIntOrDefault(req.getParameter("limit"), 100);
        String query = Optional.ofNullable(req.getParameter("q")).orElse("").trim().toLowerCase(Locale.ROOT);

        resp.setContentType("text/html; charset=UTF-8");

        StringBuilder html = new StringBuilder();
        html.append("<!doctype html><html lang=\"en\"><head>")
            .append("<meta charset=\"utf-8\"/>")
            .append("<meta name=\"viewport\" content=\"width=device-width, initial-scale=1\"/>")
            .append("<title>Application Log</title>")
            .append("<style>")
            .append("body{font-family:system-ui,-apple-system,Segoe UI,Roboto,Arial,sans-serif;margin:2rem;}")
            .append("h1{margin-bottom:0.5rem;} .meta{color:#555;margin-bottom:1rem;font-size:0.95rem;}")
            .append("form.filter{margin-bottom:1rem;} input,button{font-size:1rem;padding:0.4rem;}")
            .append("table{border-collapse:collapse;width:100%;} th,td{border:1px solid #ddd;padding:0.5rem;}")
            .append("th{background:#f3f3f3;text-align:left;} tr:nth-child(even){background:#fafafa;}")
            .append(".muted{color:#777;font-size:0.95rem;}")
            .append("</style></head><body>");

        html.append("<h1>Application Log</h1>");
        html.append("<div class=\"meta\">Path: ").append(escapeHtml(logPath.toString())).append("</div>");

        // Filter form
        html.append("<form class=\"filter\" method=\"get\" action=\"")
            .append(req.getContextPath()).append(req.getServletPath()).append("\">")
            .append("Search: <input type=\"text\" name=\"q\" value=\"").append(escapeHtml(query)).append("\"/> ")
            .append("Max lines: <input type=\"number\" min=\"1\" max=\"10000\" name=\"limit\" value=\"").append(limit).append("\"/> ")
            .append("<button type=\"submit\">Apply</button> ")
            .append("<a href=\"").append(req.getContextPath()).append(req.getServletPath()).append("\">Clear</a>")
            .append("</form>");

        // Read and format log
        if (!Files.exists(logPath)) {
            html.append("<p class=\"muted\">No log file found yet. Submit a message on the home page to create one.</p>");
        } else {
            List<String> lines;
            try (Stream<String> stream = Files.lines(logPath)) {
                lines = stream.collect(Collectors.toList());
            }

            // Show newest first (reverse order)
            Collections.reverse(lines);

            // Filter by query, if provided
            if (!query.isEmpty()) {
                lines = lines.stream()
                        .filter(l -> l.toLowerCase(Locale.ROOT).contains(query))
                        .collect(Collectors.toList());
            }

            // Limit the number of lines
            if (lines.size() > limit) {
                lines = lines.subList(0, limit);
            }

            html.append("<table>")
                .append("<thead><tr><th>#</th><th>Timestamp</th><th>Level</th><th>Session ID</th><th>Message</th></tr></thead>")
                .append("<tbody>");

            int row = 1;
            for (String line : lines) {
                // New structured format: "YYYY-MM-DDTHH:MM:SS[.sss] [LOG]: sessionId | message"
                String timestamp = "";
                String level = "";
                String sessionId = "";
                String message = line;

                // Parse timestamp and level
                int idxLevelStart = line.indexOf(" [");
                int idxLevelEnd = line.indexOf("]: ");
                if (idxLevelStart > 0 && idxLevelEnd > idxLevelStart) {
                    timestamp = line.substring(0, idxLevelStart).trim();
                    level = line.substring(idxLevelStart + 2, idxLevelEnd).trim();
                    message = line.substring(idxLevelEnd + 3);
                }

                // Parse sessionId and message
                int pipeIdx = message.indexOf("|");
                if (pipeIdx >= 0) {
                    sessionId = message.substring(0, pipeIdx).trim();
                    message = message.substring(pipeIdx + 1).trim();
                }

                html.append("<tr>")
                    .append("<td>").append(row++).append("</td>")
                    .append("<td>").append(escapeHtml(timestamp)).append("</td>")
                    .append("<td>").append(escapeHtml(level)).append("</td>")
                    .append("<td>").append(escapeHtml(sessionId)).append("</td>")
                    .append("<td>").append(escapeHtml(message)).append("</td>")
                    .append("</tr>");
            }

            html.append("</tbody></table>");
        }

        // Navigation
        html.append("<p><a href=\"").append(req.getContextPath()).append("/\">Back to Home</a></p>");
        html.append("</body></html>");

        resp.getWriter().write(html.toString());
    }

    private int parseIntOrDefault(String s, int def) {
        try { return (s == null) ? def : Integer.parseInt(s); }
        catch (NumberFormatException e) { return def; }
    }

    // Minimal escaping for HTML content
    private String escapeHtml(String s) {
        if (s == null) return "";
        return s.replace("&","&amp;")
                .replace("<","&lt;")
                .replace(">","&gt;")
                .replace("\"","&quot;");
    }
}
