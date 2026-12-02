package ru.urfu.studyassistant.app;

import com.google.inject.AbstractModule;
import com.google.inject.Singleton;
import ru.urfu.studyassistant.core.schedule.ScheduleRepository;
import ru.urfu.studyassistant.infrastructure.persistence.InMemoryScheduleRepository;

public class InMemoryModule extends AbstractModule {

    @Override
    protected void configure() {
        bind(ScheduleRepository.class).to(InMemoryScheduleRepository.class).in(Singleton.class);
    }
}