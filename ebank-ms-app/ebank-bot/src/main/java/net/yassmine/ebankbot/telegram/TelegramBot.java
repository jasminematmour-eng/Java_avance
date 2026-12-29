package net.yassmine.ebankbot.telegram;

import jakarta.annotation.PostConstruct;
import jakarta.annotation.PreDestroy;
import net.yassmine.ebankbot.agents.EbankAIAgent;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.telegram.telegrambots.client.okhttp.OkHttpTelegramClient;
import org.telegram.telegrambots.longpolling.TelegramBotsLongPollingApplication;
import org.telegram.telegrambots.longpolling.util.LongPollingSingleThreadUpdateConsumer;
import org.telegram.telegrambots.meta.api.methods.send.SendMessage;
import org.telegram.telegrambots.meta.api.objects.Update;
import org.telegram.telegrambots.meta.exceptions.TelegramApiException;
import org.telegram.telegrambots.meta.generics.TelegramClient;

@Component
public class TelegramBot implements LongPollingSingleThreadUpdateConsumer {
    private final EbankAIAgent agent;
    private final String token;
    private final TelegramClient client;
    private final TelegramBotsLongPollingApplication application =
            new TelegramBotsLongPollingApplication();

    public TelegramBot(EbankAIAgent agent, @Value("${1234567890:AAExample_Telegram_Token_123456789}") String token) {
        this.agent = agent;
        this.token = token;
        this.client = new OkHttpTelegramClient(token);
    }

    @PostConstruct
    public void start() throws TelegramApiException {
        application.registerBot(token, this);
    }

    @PreDestroy
    public void stop() throws Exception {
        application.close();
    }

    @Override
    public void consume(Update update) {
        if (!update.hasMessage() || !update.getMessage().hasText()) return;

        String chatId = String.valueOf(update.getMessage().getChatId());
        String answer = agent.chat(update.getMessage().getText(), "telegram-" + chatId);
        if (answer == null || answer.isBlank()) return;

        // Telegram limite un message à 4096 caractères
        for (int i = 0; i < answer.length(); i += 4096) {
            String part = answer.substring(i, Math.min(i + 4096, answer.length()));
            try {
                client.execute(SendMessage.builder().chatId(chatId).text(part).build());
            } catch (TelegramApiException e) {
                throw new RuntimeException(e);
            }
        }
    }
}