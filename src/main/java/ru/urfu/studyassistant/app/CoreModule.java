package ru.urfu.studyassistant.app;

import com.google.inject.AbstractModule;
import com.google.inject.Provides;
import com.google.inject.Singleton;
import com.google.inject.multibindings.Multibinder;
import ru.urfu.studyassistant.core.dialog.AddLessonCommand;
import ru.urfu.studyassistant.core.dialog.BotEngine;
import ru.urfu.studyassistant.core.dialog.Command;
import ru.urfu.studyassistant.core.dialog.HelpCommand;
import ru.urfu.studyassistant.core.dialog.LessonParser;
import ru.urfu.studyassistant.core.dialog.TodayCommand;
import ru.urfu.studyassistant.core.dialog.WeekCommand;
import ru.urfu.studyassistant.core.schedule.ScheduleService;
import ru.urfu.studyassistant.infrastructure.logging.BotLogger;
import ru.urfu.studyassistant.infrastructure.logging.Slf4jBotLogger;

import java.time.Clock;
import java.util.List;
import java.util.Set;

public class CoreModule extends AbstractModule {

    @Override
    protected void configure() {
        bind(BotLogger.class).to(Slf4jBotLogger.class).in(Singleton.class);

        bind(LessonParser.class).in(Singleton.class);
        bind(ScheduleService.class).in(Singleton.class);
        bind(BotEngine.class).in(Singleton.class);

        Multibinder<Command> commands = Multibinder.newSetBinder(binder(), Command.class);
        commands.addBinding().to(HelpCommand.class).in(Singleton.class);
        commands.addBinding().to(TodayCommand.class).in(Singleton.class);
        commands.addBinding().to(WeekCommand.class).in(Singleton.class);
        commands.addBinding().to(AddLessonCommand.class).in(Singleton.class);
    }

    @Provides
    @Singleton
    Clock clock() {
        return Clock.systemDefaultZone();
    }

    @Provides
    @Singleton
    List<Command> commandList(Set<Command> commands) {
        return List.copyOf(commands);
    }
}