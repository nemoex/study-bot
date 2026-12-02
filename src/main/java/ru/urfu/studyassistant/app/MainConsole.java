package ru.urfu.studyassistant.app;

import com.google.inject.Guice;

public final class MainConsole {

    public static void main(String[] args) throws InterruptedException {
        BotRunner runner = Guice.createInjector(new ConsoleModule())
                .getInstance(BotRunner.class);
        runner.startAll();
        runner.awaitStop();
    }
}