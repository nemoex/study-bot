package ru.urfu.studyassistant.app;

import com.google.inject.Guice;
import com.google.inject.Injector;
import com.google.inject.Key;
import com.google.inject.TypeLiteral;
import org.junit.jupiter.api.Test;
import ru.urfu.studyassistant.core.dialog.BotEngine;
import ru.urfu.studyassistant.core.model.UserId;
import ru.urfu.studyassistant.core.port.ChatPlatform;
import ru.urfu.studyassistant.core.port.Message;
import ru.urfu.studyassistant.infrastructure.console.ConsoleChatPlatform;

import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;

class ConsoleModuleTest {

    private final Injector injector = Guice.createInjector(new ConsoleModule());

    @Test
    void wiresWorkingEngineWithoutDatabase() {
        BotEngine engine = injector.getInstance(BotEngine.class);

        String reply = engine.onMessage(new Message(new UserId("u1"), "/help"));

        assertThat(reply).contains("/today", "/week", "/add");
    }

    @Test
    void providesOnlyConsolePlatform() {
        Set<ChatPlatform> platforms = injector.getInstance(
                Key.get(new TypeLiteral<Set<ChatPlatform>>() { }));

        assertThat(platforms)
                .hasSize(1)
                .hasAtLeastOneElementOfType(ConsoleChatPlatform.class);
    }
}