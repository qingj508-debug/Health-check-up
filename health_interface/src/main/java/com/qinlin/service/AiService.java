package com.qinlin.service;

/**
 * AI 对话 Dubbo 接口 (定义在 health_interface 模块)
 */
public interface AiService {

    /**
     * RAG 增强对话（带会话记忆）
     * @param question       用户问题
     * @param conversationId 会话 ID，用于区分不同用户的对话上下文
     * @return AI回答
     */
    String chat(String question, String conversationId);

    /**
     * RAG 增强对话（无记忆，兼容旧调用方）
     * @param question 用户问题
     * @return AI回答
     * @deprecated 请使用 {@link #chat(String, String)}
     */
    @Deprecated
    String chat(String question);
}
