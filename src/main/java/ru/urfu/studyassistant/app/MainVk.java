package ru.urfu.studyassistant.app;

import com.google.inject.Guice;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public final class MainVk {

    private static final Logger LOG = LoggerFactory.getLogger(MainVk.class);

    public static void main(String[] args) throws InterruptedException {
        AppConfig config;
        try {
            config = AppConfig.fromEnv();
        } catch (IllegalStateException e) {
            LOG.error(e.getMessage());
            System.exit(1);
            return;
        }

        BotRunner runner = Guice.createInjector(new VkModule(config))
                .getInstance(BotRunner.class);
        runner.startAll();
        runner.awaitStop();
    }
}