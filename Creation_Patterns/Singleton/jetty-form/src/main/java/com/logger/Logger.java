
package com.logger;

import java.io.FileWriter;
import java.io.IOException;
import java.time.LocalDateTime;

public class Logger {
    private static Logger instance;
    private static final String LOG_FILE =System.getProperty("user.dir") + "/application.log";;

    private Logger() {}

    public static synchronized Logger getInstance() {
        if (instance == null) {
            instance = new Logger();
        }
        return instance;
    }

    // Log with just a message (legacy)
    public void log(String message) {
        log(null, message);
    }

    // Log with sessionId and message (structured)
    public void log(String sessionId, String message) {
        String logEntry = LocalDateTime.now() + " [LOG]: "
            + (sessionId != null ? sessionId : "") + " | " + message;
        System.out.println(logEntry);
        try (FileWriter writer = new FileWriter(LOG_FILE, true)) {
            writer.write(logEntry + System.lineSeparator());
        } catch (IOException e) {
            System.err.println("Error writing to log file: " + e.getMessage());
        }
    }
}
