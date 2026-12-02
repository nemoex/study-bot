package ru.urfu.studyassistant.app;

import com.google.inject.AbstractModule;

public class AllModule extends AbstractModule {

    private final AppConfig config;

    public AllModule(AppConfig config) {
        this.config = config;
    }

    @Override
    protected void configure() {
        install(new CoreModule());
        install(new PersistenceModule(config));
        install(new ConsolePlatformModule());
        install(new VkPlatformModule());
    }
}