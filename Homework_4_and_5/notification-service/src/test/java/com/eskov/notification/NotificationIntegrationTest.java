package com.eskov.notification;

import com.eskov.notification.dto.OperationType;
import com.eskov.notification.dto.UserEventDto;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.icegreen.greenmail.configuration.GreenMailConfiguration;
import com.icegreen.greenmail.junit5.GreenMailExtension;
import com.icegreen.greenmail.util.ServerSetupTest;
import jakarta.mail.internet.MimeMessage;
import org.apache.kafka.clients.producer.ProducerConfig;
import org.apache.kafka.common.serialization.StringSerializer;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.RegisterExtension;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.kafka.core.DefaultKafkaProducerFactory;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.support.serializer.JsonSerializer;
import org.springframework.kafka.test.EmbeddedKafkaBroker;
import org.springframework.kafka.test.context.EmbeddedKafka;
import org.springframework.kafka.test.utils.KafkaTestUtils;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import java.time.Duration;
import java.util.Map;

import static org.awaitility.Awaitility.await;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@DirtiesContext
@EmbeddedKafka(
        partitions = 1,
        topics = {"user-events"},
        bootstrapServersProperty = "spring.kafka.bootstrap-servers"
)
class NotificationIntegrationTest {

    @RegisterExtension
    static GreenMailExtension greenMail = new GreenMailExtension(ServerSetupTest.SMTP)
            .withConfiguration(GreenMailConfiguration.aConfig().withDisabledAuthentication())
            .withPerMethodLifecycle(true);

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private EmbeddedKafkaBroker embeddedKafkaBroker;

    @Value("${app.kafka.topic}")
    private String topic;

    private KafkaTemplate<String, UserEventDto> createTestKafkaTemplate() {
        Map<String, Object> producerProps = KafkaTestUtils.producerProps(embeddedKafkaBroker);
        producerProps.put(ProducerConfig.KEY_SERIALIZER_CLASS_CONFIG, StringSerializer.class);
        producerProps.put(ProducerConfig.VALUE_SERIALIZER_CLASS_CONFIG, JsonSerializer.class);
        producerProps.put(JsonSerializer.ADD_TYPE_INFO_HEADERS, false);
        return new KafkaTemplate<>(new DefaultKafkaProducerFactory<>(producerProps));
    }

    @Test
    void shouldSendEmailWhenUserCreatedEventReceivedFromKafka() throws Exception {
        KafkaTemplate<String, UserEventDto> kafkaTemplate = createTestKafkaTemplate();
        UserEventDto event = new UserEventDto("created@gmail.com", OperationType.CREATED);

        kafkaTemplate.send(topic, event.email(), event).get();

        await().atMost(Duration.ofSeconds(15)).untilAsserted(() -> {
            MimeMessage[] receivedMessages = greenMail.getReceivedMessages();
            assertEquals(1, receivedMessages.length);
            assertEquals("created@gmail.com", receivedMessages[0].getAllRecipients()[0].toString());
            assertEquals("Добро пожаловать на eskov.com", receivedMessages[0].getSubject());
            String body = receivedMessages[0].getContent().toString();
            assertTrue(body.contains("Здравствуйте! Ваш аккаунт на сайте eskov.com был успешно создан."));
        });
    }

    @Test
    void shouldSendEmailWhenUserDeletedEventReceivedFromKafka() throws Exception {
        KafkaTemplate<String, UserEventDto> kafkaTemplate = createTestKafkaTemplate();
        UserEventDto event = new UserEventDto("deleted@ya.com", OperationType.DELETED);

        kafkaTemplate.send(topic, event.email(), event).get();

        await().atMost(Duration.ofSeconds(15)).untilAsserted(() -> {
            MimeMessage[] receivedMessages = greenMail.getReceivedMessages();
            assertEquals(1, receivedMessages.length);
            assertEquals("deleted@ya.com", receivedMessages[0].getAllRecipients()[0].toString());
            assertEquals("Удаление аккаунта на eskov.com", receivedMessages[0].getSubject());
            String body = receivedMessages[0].getContent().toString();
            assertTrue(body.contains("Здравствуйте! Ваш аккаунт был удалён."));
        });
    }

    @Test
    void shouldSendEmailViaRestApi() throws Exception {
        UserEventDto request = new UserEventDto("fakerest@example.com", OperationType.CREATED);

        mockMvc.perform(post("/api/v1/notifications")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(content().string("Уведомление успешно отправлено на fakerest@example.com"));

        MimeMessage[] receivedMessages = greenMail.getReceivedMessages();
        assertEquals(1, receivedMessages.length);
        assertEquals("fakerest@example.com", receivedMessages[0].getAllRecipients()[0].toString());
    }

    @Test
    void shouldReturnBadRequestWhenInvalidPayloadSentToRestApi() throws Exception {
        UserEventDto invalidRequest = new UserEventDto("not-an-email", null);

        mockMvc.perform(post("/api/v1/notifications")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(invalidRequest)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.email").exists())
                .andExpect(jsonPath("$.operation").exists());
    }
}
