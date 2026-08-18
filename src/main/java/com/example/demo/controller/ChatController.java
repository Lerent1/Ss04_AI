package com.example.demo.controller;

import com.example.demo.dto.OrderTicketRecord;
import com.example.demo.service.TicketService;
import lombok.RequiredArgsConstructor;
import org.springframework.ai.chat.model.ChatModel;
import org.springframework.ai.chat.prompt.Prompt;
import org.springframework.ai.openai.OpenAiChatOptions;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Flux;
@RestController
@RequestMapping("/api/v1/chat")
@RequiredArgsConstructor
public class ChatController {

    private final ChatModel chatModel;
    private final TicketService ticketService;

    @GetMapping("/order-ticket")
    public OrderTicketRecord orderTicket(@RequestParam String userMessage) {
        return ticketService.getOrderTicketRecord(userMessage);
    }

    @GetMapping(value = "/stream", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public Flux<String> chatStream(@RequestParam String userMessage) {

        OpenAiChatOptions options = OpenAiChatOptions.builder()
                .temperature(0.5)
                .maxTokens(500)
                .build();

        Prompt prompt = new Prompt(userMessage, options);

        return chatModel.stream(prompt)
                .map(response -> {
                    if (response.getResult() != null
                            && response.getResult().getOutput().getText() != null) {
                        return response.getResult().getOutput().getText();
                    } else {
                        return "";
                    }
                });
    }

}