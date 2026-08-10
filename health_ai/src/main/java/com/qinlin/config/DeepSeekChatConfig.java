package com.qinlin.config;

import com.alibaba.cloud.ai.dashscope.api.DashScopeApi;
import com.alibaba.cloud.ai.dashscope.chat.DashScopeChatModel;
import com.alibaba.cloud.ai.dashscope.chat.DashScopeChatOptions;
import com.alibaba.cloud.ai.memory.redis.JedisRedisChatMemoryRepository;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.client.advisor.MessageChatMemoryAdvisor;
import org.springframework.ai.chat.memory.MessageWindowChatMemory;
import org.springframework.ai.chat.model.ChatModel;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * DashScope ChatClient 配置 (Spring AI Alibaba)。
 * <p>
 * 使用 {@link DashScopeChatModel} 通过阿里云 DashScope 平台调用 deepseek-v3 模型。
 * <p>
 * 对话记忆使用 Spring AI Alibaba 官方提供的
 * {@link JedisRedisChatMemoryRepository} + {@link MessageChatMemoryAdvisor}，
 * 作为 defaultAdvisors 注册到 ChatClient，开箱即用。
 */
@Configuration
public class DeepSeekChatConfig {

    private static final String DEEPSEEK_MODEL = "deepseek-v3";

    @Value("${spring.data.redis.host}")
    private String redisHost;

    @Value("${spring.data.redis.port}")
    private int redisPort;

    @Value("${spring.data.redis.password:}")
    private String redisPassword;

    /**
     * DashScope ChatModel — 通过 DashScope API 调用 deepseek-v3
     */
    @Bean(name = "deepseek")
    public ChatModel deepSeek() {
        return DashScopeChatModel.builder()
                .dashScopeApi(DashScopeApi.builder()
                        .apiKey(System.getenv("aliQwen-api"))
                        .build())
                .defaultOptions(
                        DashScopeChatOptions.builder().withModel(DEEPSEEK_MODEL).build()
                )
                .build();
    }

    /**
     * Jedis Redis 对话记忆仓库 — Spring AI Alibaba 官方实现
     */
    @Bean
    public JedisRedisChatMemoryRepository redisChatMemoryRepository() {
        var builder = JedisRedisChatMemoryRepository.builder()
                .host(redisHost)
                .port(redisPort);
        if (redisPassword != null && !redisPassword.isEmpty()) {
            builder.password(redisPassword);
        }
        return builder.build();
    }

    /**
     * ChatClient — 预装记忆 Advisor，RAG Advisor 在 RagService 中 per-request 添加
     */
    @Bean(name = "deepseekChatClient")
    public ChatClient deepseekChatClient(ChatModel deepseek,
                                          JedisRedisChatMemoryRepository redisChatMemoryRepository) {
        MessageWindowChatMemory windowChatMemory = MessageWindowChatMemory.builder()
                .chatMemoryRepository(redisChatMemoryRepository)
                .maxMessages(20)
                .build();

        return ChatClient.builder(deepseek)
                .defaultOptions(DashScopeChatOptions.builder()
                        .withModel(DEEPSEEK_MODEL)
                        .build())
                .defaultAdvisors(MessageChatMemoryAdvisor.builder(windowChatMemory).build())
                .build();
    }
}
