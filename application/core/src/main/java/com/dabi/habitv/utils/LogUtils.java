package com.dabi.habitv.utils;

import ch.qos.logback.classic.LoggerContext;
import ch.qos.logback.classic.joran.JoranConfigurator;
import ch.qos.logback.core.joran.spi.JoranException;
import com.dabi.habitv.api.plugin.exception.TechnicalException;
import java.io.IOException;
import java.io.InputStream;
import org.slf4j.LoggerFactory;

/**
 * Reloads Logback using {@code logback.xml}, injecting the log file path from {@link DirUtils}.
 */
public final class LogUtils {

    private LogUtils() {}

    public static void updateLog4jConfiguration() {
        LoggerContext context = (LoggerContext) LoggerFactory.getILoggerFactory();
        context.putProperty("LOG_FILE", DirUtils.getLogFileSlash());
        JoranConfigurator configurator = new JoranConfigurator();
        configurator.setContext(context);
        context.reset();
        try (InputStream in = ClassLoader.getSystemClassLoader().getResourceAsStream("logback.xml")) {
            if (in == null) {
                throw new TechnicalException(new IllegalStateException("logback.xml missing from classpath"));
            }
            configurator.doConfigure(in);
        } catch (JoranException | IOException e) {
            throw new TechnicalException(e);
        }
    }
}
