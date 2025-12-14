package com.hotelabc.util;

import java.io.IOException;
import java.util.logging.*;

public class LoggerUtil {
    private static final Logger logger = Logger.getLogger("HotelABC");

    static {
        try {
            FileHandler fh = new FileHandler("system_logs.%g.log", 1024 * 1024, 10, true);
            fh.setFormatter(new SimpleFormatter());
            logger.addHandler(fh);
            logger.setLevel(Level.INFO);
        } catch (IOException e) {
            Logger.getLogger(LoggerUtil.class.getName()).log(Level.SEVERE, "Failed to init logger", e);
        }
    }

    public static Logger getLogger() {
        return logger;
    }
}
