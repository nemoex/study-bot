package ru.urfu.studyassistant.infrastructure.logging;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import ru.urfu.studyassistant.core.model.UserId;

@Singleton
public class Slf4jBotLogger implements BotLogger {

    private static final String INCOMING = "BOT IN <- {}: {}";
    private static final String OUTGOING = "BOT OUT -> {}: {}";

    private final Logger logger;

    @Inject
    public Slf4jBotLogger() {
        this(LoggerFactory.getLogger(BotLogger.class));
    }

    // Только для тестов
    Slf4jBotLogger(Logger logger) {
        this.logger = logger;
    }

    @Override
    public void info(String message) {
        logger.info(message);
    }

    @Override
    public void error(String message, Throwable cause) {
        logger.error(message, cause);
    }

    @Override
    public void logIncoming(UserId userId, String text) {
        logger.info(INCOMING, userId.value(), text);
    }

    @Override
    public void logOutgoing(UserId userId, String text) {
        logger.info(OUTGOING, userId.value(), text);
    }
}