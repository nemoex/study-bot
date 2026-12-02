package ru.urfu.studyassistant.app;

import com.google.inject.AbstractModule;
import com.google.inject.Provides;
import com.google.inject.Singleton;
import com.google.inject.multibindings.Multibinder;
import ru.urfu.studyassistant.core.port.ChatPlatform;
import ru.urfu.studyassistant.infrastructure.logging.BotLogger;
import ru.urfu.studyassistant.infrastructure.vk.VkChatPlatform;
import ru.urfu.studyassistant.infrastructure.vk.VkConfig;

import java.net.http.HttpClient;
import java.time.Duration;

public class VkPlatformModule extends AbstractModule {

    @Override
    protected void configure() {
        Multibinder<ChatPlatform> platforms = Multibinder.newSetBinder(binder(), ChatPlatform.class);
        platforms.addBinding().to(VkChatPlatform.class).in(Singleton.class);
    }

    @Provides
    @Singleton
    VkConfig vkConfig(AppConfig config) {
        return VkConfig.fromValues(config.vkGroupId(), config.vkToken());
    }

    @Provides
    @Singleton
    HttpClient httpClient() {
        return HttpClient.newBuilder()
                .connectTimeout(Duration.ofSeconds(10))
                .build();
    }

    @Provides
    @Singleton
    VkChatPlatform vkChatPlatform(VkConfig vkConfig, BotLogger logger, HttpClient httpClient) {
        return new VkChatPlatform(vkConfig.groupId(), vkConfig.accessToken(), logger, httpClient);
    }
}