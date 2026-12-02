package ru.urfu.studyassistant.app;

import com.google.inject.AbstractModule;

public class ConsoleModule extends AbstractModule {

    @Override
    protected void configure() {
        install(new CoreModule());
        install(new InMemoryModule());
        install(new ConsolePlatformModule());
    }
}