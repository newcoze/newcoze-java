package com.newcoze.openapi.service.service.common;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class NewcozeLoggerFactory {
  private static volatile Logger logger = LoggerFactory.getLogger("com.newcoze.openapi");

  public static Logger getLogger() {
    return logger;
  }

  public static void setLogger(Logger customLogger) {
    if (customLogger != null) {
      logger = customLogger;
    }
  }
}
