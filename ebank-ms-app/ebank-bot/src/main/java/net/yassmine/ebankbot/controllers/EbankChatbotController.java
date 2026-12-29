package net.yassmine.ebankbot.controllers;

import net.yassmine.ebankbot.agents.EbankAIAgent;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Flux;

@RestController
public class EbankChatbotController {
    private final EbankAIAgent agent;

    public EbankChatbotController(EbankAIAgent agent) {
        this.agent = agent;
    }

    @GetMapping("/chat")
    public String chat(@RequestParam(name = "query", defaultValue = "Bonjour") String query) {
        return agent.chat(query, "web");
    }

    @GetMapping(value = "/chatStream", produces = MediaType.TEXT_PLAIN_VALUE + ";charset=UTF-8")
    public Flux<String> chatStream(@RequestParam(name = "query", defaultValue = "Bonjour") String query) {
        return agent.chatStream(query, "web");
    }
}
