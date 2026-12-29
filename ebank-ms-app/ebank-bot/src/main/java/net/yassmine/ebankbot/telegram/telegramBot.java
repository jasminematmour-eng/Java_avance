
package net.yassmine.ebankbot.telegram;

import org.springframework.stereotype.Component;

@Component
class telegramBot {

    public void sendMessage(String chatId, String message) {
        System.out.println("Telegram message envoyé à " + chatId + " : " + message);
    }

    public void receiveMessage(String message) {
        System.out.println("Message Telegram reçu : " + message);
    }
}