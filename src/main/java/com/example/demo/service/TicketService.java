package com.example.demo.service;

import com.example.demo.dto.OrderTicketRecord;
import lombok.RequiredArgsConstructor;
import org.springframework.ai.chat.model.ChatModel;
import org.springframework.ai.chat.prompt.Prompt;
import org.springframework.ai.chat.prompt.PromptTemplate;
import org.springframework.ai.converter.BeanOutputConverter;
import org.springframework.ai.openai.OpenAiChatOptions;
import org.springframework.stereotype.Service;

import java.util.Map;

@Service
@RequiredArgsConstructor
public class TicketService {

    private final ChatModel chatModel;

    public OrderTicketRecord getOrderTicketRecord(String userMessage) {

        BeanOutputConverter<OrderTicketRecord> converter =
                new BeanOutputConverter<>(OrderTicketRecord.class);

        String template = """
                Bạn là trợ lý AI, phân tích yêu cầu đặt lịch khám và trả về JSON
                Sử dụng định dạng được cung cấp
                Chỉ trả về những dữ liệu khớp với định dạng chỉ dẫn
                
                Yêu cầu đặt lịch:
                {rawText}
                
                Định dạng:
                {formatInstructions}
                """;

        OpenAiChatOptions options = OpenAiChatOptions.builder()
                .temperature(0.3)
                .maxTokens(1000)
                .build();

        Prompt prompt = new PromptTemplate(template).create(
                Map.of(
                        "rawText", userMessage,
                        "formatInstructions", converter.getFormat()
                )
        );

        prompt = new Prompt(prompt.getInstructions(), options);

        String json = chatModel.call(prompt)
                .getResult()
                .getOutput()
                .getText();

        return converter.convert(json);
    }
}