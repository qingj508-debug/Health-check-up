package com.qinlin.controller;

import com.qinlin.entity.Result;
import com.qinlin.service.RagService;
import com.qinlin.service.VectorInitService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Flux;

import java.util.Map;
import java.util.UUID;

/**
 * RAG 对话 Controller — 支持流式输出、会话记忆、会话管理。
 */
@RestController
@RequestMapping("/api/ai")
@RequiredArgsConstructor
public class RagController {

    private final RagService ragService;
    private final VectorInitService vectorInitService;

    /**
     * 创建新会话，返回 conversationId
     * POST /api/ai/conversation
     */
    @PostMapping("/conversation")
    public Result createConversation() {
        String conversationId = UUID.randomUUID().toString();
        return new Result(true, "会话创建成功", Map.of("conversationId", conversationId));
    }

    /**
     * RAG 智能问答（非流式，带记忆）
     * POST /api/ai/chat
     * Body: {"question": "有什么体检套餐推荐？", "conversationId": "uuid-string"}
     */
    @PostMapping("/chat")
    public Result chat(@RequestBody Map<String, String> body) {
        String question = body.get("question");
        if (question == null || question.isBlank()) {
            return new Result(false, "问题不能为空");
        }
        // conversationId 可选：不传则自动生成新会话
        String conversationId = body.getOrDefault("conversationId", UUID.randomUUID().toString());
        String answer = ragService.chat(question, conversationId);
        return new Result(true, "成功", answer, conversationId);
    }

    /**
     * RAG 智能问答（流式 SSE，带记忆）
     * POST /api/ai/chat/stream
     * Body: {"question": "...", "conversationId": "uuid-string"}
     * 返回 text/event-stream，逐字推送
     */
    @PostMapping(value = "/chat/stream", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public Flux<String> chatStream(@RequestBody Map<String, String> body) {
        String question = body.get("question");
        if (question == null || question.isBlank()) {
            return Flux.just("data: 问题不能为空\n\n");
        }
        String conversationId = body.getOrDefault("conversationId", UUID.randomUUID().toString());
        return ragService.chatStream(question, conversationId);
    }

    /**
     * 手动触发全量同步接口
     * POST /api/ai/reindex
     */
    @PostMapping("/reindex")
    public Result reindex() {
        String msg = vectorInitService.rebuildAll();
        return new Result(true, msg);
    }
}
