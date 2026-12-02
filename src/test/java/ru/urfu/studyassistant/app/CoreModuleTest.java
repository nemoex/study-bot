package ru.urfu.studyassistant.app;

import com.google.inject.Guice;
import com.google.inject.Injector;
import com.google.inject.Key;
import com.google.inject.TypeLiteral;
import org.junit.jupiter.api.Test;
import ru.urfu.studyassistant.core.dialog.AddLessonCommand;
import ru.urfu.studyassistant.core.dialog.BotEngine;
import ru.urfu.studyassistant.core.dialog.Command;
import ru.urfu.studyassistant.core.dialog.HelpCommand;
import ru.urfu.studyassistant.core.dialog.TodayCommand;
import ru.urfu.studyassistant.core.dialog.WeekCommand;

import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;

class CoreModuleTest {

    private final Injector injector = Guice.createInjector(new CoreModule(), new InMemoryModule());

    @Test
    void registersAllCommandsInMultibinder() {
        Set<Command> commands = injector.getInstance(Key.get(new TypeLiteral<Set<Command>>() { }));

        assertThat(commands)
                .hasSize(4)
                .hasAtLeastOneElementOfType(HelpCommand.class)
                .hasAtLeastOneElementOfType(TodayCommand.class)
                .hasAtLeastOneElementOfType(WeekCommand.class)
                .hasAtLeastOneElementOfType(AddLessonCommand.class);
    }

    @Test
    void buildsEngineAsSingleton() {
        assertThat(injector.getInstance(BotEngine.class))
                .isSameAs(injector.getInstance(BotEngine.class));
    }
}