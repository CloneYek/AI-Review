package com.xiaoyu.superreview.controller;

import com.xiaoyu.superreview.service.ChatService;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Flux;

import java.util.Map;

@RestController
@RequestMapping("/api/knowledge-bases/{kbId}/chat")
public class ChatController {

    private final ChatService chatService;

    public ChatController(ChatService chatService) {
        this.chatService = chatService;
    }

    @PostMapping
    public Map<String, Object> chat(@PathVariable Long kbId, @RequestBody Map<String, String> body) {
        String message = body.get("message");
        String conversationId = body.getOrDefault("conversationId", "default");
        String reply = chatService.chat(kbId, message, conversationId);
        return Map.of("reply", reply);
    }

    @PostMapping(value = "/stream", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public Flux<String> chatStream(@PathVariable Long kbId, @RequestBody Map<String, String> body) {
        String message = body.get("message");
        return chatService.chatStream(kbId, message);
    }
}
