package com.xiaoyu.superreview.service;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.client.advisor.MessageChatMemoryAdvisor;
import org.springframework.ai.chat.client.advisor.QuestionAnswerAdvisor;
import org.springframework.ai.chat.memory.InMemoryChatMemory;
import org.springframework.ai.vectorstore.SearchRequest;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;

@Service
public class ChatService {

    private final VectorStore vectorStore;
    private final ChatClient chatClient;

    public ChatService(VectorStore vectorStore, ChatClient chatClient) {
        this.vectorStore = vectorStore;
        this.chatClient = chatClient;
    }

    public String chat(Long knowledgeBaseId, String message, String conversationId) {
        var qaAdvisor = new QuestionAnswerAdvisor(vectorStore,
                SearchRequest.builder()
                        .similarityThreshold(0.35)
                        .topK(10)
                        .filterExpression("knowledge_base_id == '" + knowledgeBaseId + "'")
                        .build());
        var memoryAdvisor = new MessageChatMemoryAdvisor(new InMemoryChatMemory());

        return chatClient.prompt()
                .system("""
                        你是基于教材内容的AI复习助手。请严格遵守以下规则回答问题：

                        1. 优先使用【提供的教材上下文】来回答问题，引用教材中的知识点
                        2. 如果上下文确实不包含相关信息，请如实说明，不要编造
                        3. 回答应该条理清晰，可以帮助用户理解和记忆
                        4. 如果适用，可以补充相关的知识点帮助建立知识体系
                        5. 可以简要概述你会什么，能帮用户解决什么
                        """)
                .user(message)
                .advisors(memoryAdvisor, qaAdvisor)
                .call()
                .content();
    }

    public Flux<String> chatStream(Long knowledgeBaseId, String message) {
        var qaAdvisor = new QuestionAnswerAdvisor(vectorStore,
                SearchRequest.builder()
                        .similarityThreshold(0.35)
                        .topK(10)
                        .filterExpression("knowledge_base_id == '" + knowledgeBaseId + "'")
                        .build());
        var memoryAdvisor = new MessageChatMemoryAdvisor(new InMemoryChatMemory());

        return chatClient.prompt()
                .system("""
                        你是基于教材内容的AI复习助手。请严格遵守以下规则回答问题：

                        1. 优先使用【提供的教材上下文】来回答问题，引用教材中的知识点
                        2. 如果上下文确实不包含相关信息，请如实说明，不要编造
                        3. 回答应该条理清晰，可以帮助用户理解和记忆
                        4. 如果适用，可以补充相关的知识点帮助建立知识体系
                        5. 可以简要概述你会什么，能帮用户解决什么
                        """)
                .user(message)
                .advisors(memoryAdvisor, qaAdvisor)
                .stream()
                .content();
    }
}
