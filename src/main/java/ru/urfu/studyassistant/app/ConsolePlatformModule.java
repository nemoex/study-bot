package ru.urfu.studyassistant.app;

import com.google.inject.AbstractModule;
import com.google.inject.Singleton;
import com.google.inject.multibindings.Multibinder;
import com.google.inject.name.Names;
import ru.urfu.studyassistant.core.model.UserId;
import ru.urfu.studyassistant.core.port.ChatPlatform;
import ru.urfu.studyassistant.infrastructure.console.ConsoleChatPlatform;

import java.util.Scanner;

public class ConsolePlatformModule extends AbstractModule {

    @Override
    protected void configure() {
        bind(Scanner.class).toInstance(new Scanner(System.in));
        bind(UserId.class)
                .annotatedWith(Names.named(ConsoleChatPlatform.CONSOLE_USER_ID))
                .toInstance(new UserId("local-user"));

        Multibinder<ChatPlatform> platforms = Multibinder.newSetBinder(binder(), ChatPlatform.class);
        platforms.addBinding().to(ConsoleChatPlatform.class).in(Singleton.class);
    }
}