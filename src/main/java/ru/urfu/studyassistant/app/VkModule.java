package ru.urfu.studyassistant.app;

import com.google.inject.AbstractModule;

public class VkModule extends AbstractModule {

    private final AppConfig config;

    public VkModule(AppConfig config) {
        this.config = config;
    }

    @Override
    protected void configure() {
        install(new CoreModule());
        install(new PersistenceModule(config));
        install(new VkPlatformModule());
    }
}