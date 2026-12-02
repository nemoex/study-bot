package ru.urfu.studyassistant.infrastructure.vk;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import ru.urfu.studyassistant.core.model.UserId;
import ru.urfu.studyassistant.core.port.Message;
import ru.urfu.studyassistant.core.port.MessageHandler;
import ru.urfu.studyassistant.infrastructure.logging.BotLogger;

import java.io.IOException;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.contains;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class VkChatPlatformTest {

    @Mock
    private HttpClient httpClient;
    @Mock
    private BotLogger logger;
    @Mock
    private MessageHandler handler;

    private VkChatPlatform platform;

    @BeforeEach
    void setUp() {
        platform = new VkChatPlatform("123", "test_token", logger, httpClient);
        platform.setHandler(handler);
    }

    @SuppressWarnings("unchecked")
    private HttpResponse<String> mockResponse(String body) {
        HttpResponse<String> resp = mock(HttpResponse.class);
        when(resp.body()).thenReturn(body);
        return resp;
    }

    @Test
    @SuppressWarnings("unchecked")
    void sendIncludesKeyboardAndAttachment() throws Exception {
        HttpResponse<String> resp = mock(HttpResponse.class);
        when(httpClient.send(any(HttpRequest.class), any(HttpResponse.BodyHandler.class)))
                .thenReturn(resp);

        platform.send(new UserId("vk-42"), "Привет", VkKeyboard.mainMenu(), "photo-1_2");

        ArgumentCaptor<HttpRequest> captor = ArgumentCaptor.forClass(HttpRequest.class);
        verify(httpClient).send(captor.capture(), any(HttpResponse.BodyHandler.class));

        String url = captor.getValue().uri().toString();
        assertThat(url).contains("messages.send");
        assertThat(url).contains("user_id=42");
        assertThat(url).contains("access_token=test_token");
        assertThat(url).contains("keyboard=");
        assertThat(url).contains("attachment=photo-1_2");
    }

    @Test
    @SuppressWarnings("unchecked")
    void sendLogsErrorOnHttpFailure() throws Exception {
        when(httpClient.send(any(HttpRequest.class), any(HttpResponse.BodyHandler.class)))
                .thenThrow(new IOException("Network down"));

        platform.send(new UserId("vk-42"), "Привет");

        verify(logger).error(contains("vk-42"), any(IOException.class));
    }

    @Test
    @SuppressWarnings("unchecked")
    void runHandlesMessageNewAndSendsReply() throws Exception {
        HttpResponse<String> lpServer = mockResponse(
                "{\"response\":{\"server\":\"https://lp.vk.com/wh\",\"key\":\"k1\",\"ts\":\"1\"}}");
        HttpResponse<String> lpUpdate = mockResponse("""
                {
                  "ts": "2",
                  "updates": [
                    {
                      "type": "message_new",
                      "object": {
                        "message": { "from_id": 777, "text": "/today" }
                      }
                    }
                  ]
                }
                """);
        HttpResponse<String> sendOk = mock(HttpResponse.class);

        when(httpClient.send(any(HttpRequest.class), any(HttpResponse.BodyHandler.class)))
                .thenReturn(lpServer, lpUpdate, sendOk)
                .thenThrow(new InterruptedException("stop"));

        when(handler.onMessage(new Message(new UserId("vk-777"), "/today")))
                .thenReturn("Пары на сегодня");

        platform.run();
        Thread.interrupted();

        verify(logger).logIncoming(new UserId("vk-777"), "/today");
        verify(logger).logOutgoing(new UserId("vk-777"), "Пары на сегодня");

        ArgumentCaptor<HttpRequest> captor = ArgumentCaptor.forClass(HttpRequest.class);
        verify(httpClient, times(4)).send(captor.capture(), any(HttpResponse.BodyHandler.class));

        String sendUrl = captor.getAllValues().get(2).uri().toString();
        assertThat(sendUrl).contains("messages.send");
        assertThat(sendUrl).contains("user_id=777");
        assertThat(sendUrl).contains("keyboard=");
    }

    @Test
    @SuppressWarnings("unchecked")
    void runReconnectsOnFailedLongPoll() throws Exception {
        HttpResponse<String> lpServer1 = mockResponse(
                "{\"response\":{\"server\":\"https://lp.vk.com/wh1\",\"key\":\"k1\",\"ts\":\"1\"}}");
        HttpResponse<String> lpFailed = mockResponse("{\"failed\":2}");
        HttpResponse<String> lpServer2 = mockResponse(
                "{\"response\":{\"server\":\"https://lp.vk.com/wh2\",\"key\":\"k2\",\"ts\":\"10\"}}");

        when(httpClient.send(any(HttpRequest.class), any(HttpResponse.BodyHandler.class)))
                .thenReturn(lpServer1, lpFailed, lpServer2)
                .thenThrow(new InterruptedException("stop"));

        platform.run();
        Thread.interrupted();

        verify(logger).info(contains("переподключаемся"));
        verify(httpClient, times(4)).send(any(HttpRequest.class), any(HttpResponse.BodyHandler.class));
    }

    @Test
    @SuppressWarnings("unchecked")
    void runLogsCriticalErrorOnInitialFailure() throws Exception {
        when(httpClient.send(any(HttpRequest.class), any(HttpResponse.BodyHandler.class)))
                .thenThrow(new IOException("Timeout"));

        platform.run();

        verify(logger).error(eq("Критическая ошибка в работе VkChatPlatform"), any(IOException.class));
    }

    @Test
    void mainMenuKeyboardContainsExpectedCommands() {
        String json = VkKeyboard.mainMenu().toJson();

        assertThat(json).contains("/today", "/week", "/help");
        assertThat(json).contains("\"one_time\":false");
    }
}