package ru.urfu.studyassistant.infrastructure.logging;

import ch.qos.logback.classic.Level;
import ch.qos.logback.classic.spi.ILoggingEvent;
import ch.qos.logback.core.read.ListAppender;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.slf4j.LoggerFactory;
import ru.urfu.studyassistant.core.model.UserId;

import static org.assertj.core.api.Assertions.assertThat;

class Slf4jBotLoggerTest {

    private static final String LOGGER_NAME = "test.Slf4jBotLogger";

    private final ListAppender<ILoggingEvent> appender = new ListAppender<>();
    private ch.qos.logback.classic.Logger logbackLogger;
    private Slf4jBotLogger botLogger;

    private final UserId user = new UserId("u1");

    @BeforeEach
    void setUp() {
        appender.start();

        logbackLogger = (ch.qos.logback.classic.Logger) LoggerFactory.getLogger(LOGGER_NAME);
        logbackLogger.setLevel(Level.DEBUG);
        logbackLogger.setAdditive(false);
        logbackLogger.addAppender(appender);

        botLogger = new Slf4jBotLogger(logbackLogger);
    }

    @AfterEach
    void tearDown() {
        logbackLogger.detachAppender(appender);
        appender.stop();
    }

    private ILoggingEvent onlyEvent() {
        assertThat(appender.list).hasSize(1);
        return appender.list.get(0);
    }

    @Test
    void infoGoesToInfoLevel() {
        botLogger.info("started");

        ILoggingEvent event = onlyEvent();
        assertThat(event.getLevel()).isEqualTo(Level.INFO);
        assertThat(event.getFormattedMessage()).isEqualTo("started");
    }

    @Test
    void incomingAndOutgoingAreMarked() {
        botLogger.logIncoming(user, "/help");
        botLogger.logOutgoing(user, "reply");

        assertThat(appender.list)
                .extracting(ILoggingEvent::getFormattedMessage)
                .containsExactly("BOT IN <- u1: /help", "BOT OUT -> u1: reply");
    }

    @Test
    void errorKeepsThrowable() {
        botLogger.error("boom", new IllegalStateException("bad"));

        ILoggingEvent event = onlyEvent();
        assertThat(event.getLevel()).isEqualTo(Level.ERROR);
        assertThat(event.getFormattedMessage()).isEqualTo("boom");
        assertThat(event.getThrowableProxy()).isNotNull();
        assertThat(event.getThrowableProxy().getMessage()).isEqualTo("bad");
    }
}