package net.yassmine.ebankbot.discord;

import jakarta.annotation.PostConstruct;
import jakarta.annotation.PreDestroy;
import net.dv8tion.jda.api.JDA;
import net.dv8tion.jda.api.JDABuilder;
import net.dv8tion.jda.api.events.message.MessageReceivedEvent;
import net.dv8tion.jda.api.hooks.ListenerAdapter;
import net.dv8tion.jda.api.requests.GatewayIntent;
import net.yassmine.ebankbot.agents.EbankAIAgent;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

@Component
public class DiscordBot extends ListenerAdapter {
    private final EbankAIAgent agent;
    private final String token;
    private JDA jda;

    public DiscordBot(EbankAIAgent agent, @Value("${discord.token}") String token) {
        this.agent = agent;
        this.token = token;
    }

    @PostConstruct
    public void start() {
        jda = JDABuilder.createDefault(token)
                .enableIntents(GatewayIntent.MESSAGE_CONTENT)
                .addEventListeners(this)
                .build();
    }

    @PreDestroy
    public void stop() {
        if (jda != null) jda.shutdown();
    }

    @Override
    public void onMessageReceived(MessageReceivedEvent event) {
        if (event.getAuthor().isBot()) return;
        String question = event.getMessage().getContentRaw();
        if (question.isBlank()) return;

        event.getChannel().sendTyping().queue();
        String answer = agent.chat(question, event.getChannel().getId());
        if (answer == null || answer.isBlank()) return;

        // Discord refuse les messages de plus de 2000 caractères
        for (int i = 0; i < answer.length(); i += 2000) {
            String part = answer.substring(i, Math.min(i + 2000, answer.length()));
            event.getChannel().sendMessage(part).queue();
        }
    }
}
