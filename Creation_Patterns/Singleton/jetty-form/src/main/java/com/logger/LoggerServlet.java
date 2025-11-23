
package com.logger;

import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;

public class LoggerServlet extends HttpServlet {

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        
      //  HttpSession session = request.getSession(false); // do not create

        req.setCharacterEncoding("UTF-8");

        String name = req.getParameter("name");
        String food = req.getParameter("food");

        // Get session and session ID
        var session = req.getSession();
        String sessionId = session.getId();

        // Use the Singleton Logger (structured log: sessionId, message)
        Logger logger = Logger.getInstance();
        logger.log(sessionId, "User: " + name + " | Favorite Thanksgiving food: " + food);

        // Explicit Singleton demonstration:
        Logger another = Logger.getInstance();
        boolean sameInstance = (logger == another);
        int identityHash = System.identityHashCode(logger);

        resp.setContentType("text/html; charset=UTF-8");
        resp.getWriter().println(
            "<!doctype html>" +
            "<html lang='en'><head><meta charset='utf-8'/>" +
            "<title>Logged</title>" +
            "<style>body{font-family:sans-serif;margin:2rem}</style>" +
            // Auto-redirect back to the form after 3 seconds
            "<script>setTimeout(function(){ window.location.href='index.html'; }, 3000);</script>" +
            "</head><body>" +
            "<h2>Logged successfully!</h2>" +
            "<p><strong>Name:</strong> " + escape(name) + "</p>" +
            "<p><strong>Favorite Thanksgiving food:</strong> " + escape(food) + "</p>" +
            "<p><strong>Session ID:</strong> <code>" + escape(sessionId) + "</code></p>" +
            "<hr/>" +
            "<h3>Singleton demonstration</h3>" +
            "<p>logger == anotherLogger ? <strong>" + sameInstance + "</strong></p>" +
            "<p>Singleton instance identityHashCode: <code>" + identityHash + "</code></p>" +
            "<p>You will be returned to the form in 3 seconds...</p>" +
            "</body></html>"
        );
    }

    // Minimal HTML escaping for safety in this demo (not full XSS protection)
    private static String escape(String s) {
        if (s == null) return "";
        return s.replace("&", "&amp;")
                .replace("<", "&lt;")
                .replace(">", "&gt;");
    }
}
