package br.com.nebulosaforgestudios.chroniclesofetherion.playerassistant.presentation.controllers;

import java.util.List;
import java.util.stream.Collectors;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.client.advisor.vectorstore.QuestionAnswerAdvisor;
import org.springframework.ai.document.Document;
import org.springframework.ai.vectorstore.SearchRequest;
import org.springframework.ai.vectorstore.pgvector.PgVectorStore;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RestController;

import br.com.nebulosaforgestudios.chroniclesofetherion.playerassistant.presentation.transferObjects.AssistantResponse;
import br.com.nebulosaforgestudios.chroniclesofetherion.playerassistant.presentation.transferObjects.ChatMessage;
import org.springframework.web.bind.annotation.RequestBody;

import org.springframework.web.bind.annotation.PostMapping;

@RestController
public class ChatController {

    private final ChatClient chatClient;
    private final PgVectorStore vectorStore;

    public ChatController(ChatClient.Builder builder, PgVectorStore vectorStore) {
        this.vectorStore = vectorStore;

        this.chatClient = builder
                .defaultSystem("""
                            Você é um assistente que responde SOMENTE
                            com base nos documentos fornecidos.

                            Não utilize conhecimento externo.

                            Se a resposta não estiver nos documentos,
                            responda:
                            "Não encontrei essa informação na base documental."
                        """)
                .defaultAdvisors(
                        QuestionAnswerAdvisor.builder(vectorStore).build())
                .build();
    }

    @PostMapping("/chat")
    public ResponseEntity<AssistantResponse> chat(@RequestBody ChatMessage chatMessage) {
        List<Document> documents = vectorStore.similaritySearch(
                SearchRequest.builder()
                        .query(chatMessage.message())
                        .topK(1)
                        .build());

        String context = documents.stream()
                .map(Document::getText)
                .map(this::cleanText)
                .collect(Collectors.joining("\n\n"));

        String assistantResponse = chatClient.prompt()
                .user("""
                        Contexto:
                        %s

                        Pergunta:
                        %s
                        """.formatted(context, chatMessage.message()))
                .call()
                .content();

        return ResponseEntity.ok(
                new AssistantResponse(assistantResponse, context));
    }

    private String cleanText(String text) {
        if (text == null) {
            return "";
        }

        return text
                .replaceAll("\\s+", " ")
                .replace("\n", " ")
                .trim();
    }

}
