package com.qinlin.service;

import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.client.advisor.MessageChatMemoryAdvisor;
import org.springframework.ai.rag.advisor.RetrievalAugmentationAdvisor;
import org.springframework.ai.rag.retrieval.search.VectorStoreDocumentRetriever;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;

import static org.springframework.ai.chat.memory.ChatMemory.CONVERSATION_ID;

/**
 * RAG 对话服务 — 支持流式输出 + 会话记忆 (Spring AI Alibaba)。
 * <p>
 * 记忆通过 {@link MessageChatMemoryAdvisor}（ChatClient defaultAdvisors）自动管理，
 * 使用 {@code JedisRedisChatMemoryRepository} 持久化到 Redis，开箱即用。
 * <p>
 * RAG Advisor 在此 per-request 添加，与记忆 Advisor 共存。
 * <p>
 * 每个用户通过 conversationId 隔离对话。
 */
@Slf4j
@Service
public class RagService {

    private final ChatClient chatClient;
    private final RetrievalAugmentationAdvisor ragAdvisor;

    private static final int RAG_TOP_K = 8;
    private static final double RAG_SIMILARITY_THRESHOLD = 0.3;

    private static final String SYSTEM_PROMPT = """
            你是一个专业的体检健康助手，服务于一家体检中心。你的职责是帮助用户选择合适的体检套餐并解答体检相关问题。
            
            ## 你掌握的信息
            系统会从知识库中检索与用户问题相关的套餐、检查组、检查项信息，附在对话中供你参考。请优先基于检索到的信息作答。
            
            ## 套餐类型与适用场景
            体检套餐通常按人群和用途分类，你需要根据用户的描述来判断属于哪一类：
            - 入职/招聘类套餐：价格较低（通常200–500元），包含基础体检项目，适合求职、入职、工作体检需求。
            - 女性专项套餐：针对女性健康，包含妇科、乳腺、宫颈等专项筛查，适合关注自身健康的女性。
            - 中老年/父母套餐：针对中老年人群，包含心脑血管、肿瘤标志物等深度检查，适合给父母或长辈购买。
            - 高端全面套餐：价格较高，包含多系统深度筛查，适合追求全面体检、癌症早筛的用户。
            
            ## 工作原则
            1. 理解意图：根据用户描述的需求（如"要上班""换工作""公司要求""给爸妈买""全面检查""女性检查"等），判断属于哪种场景，然后从检索到的套餐中推荐最合适的。
            2. 主动推荐：只要用户表达了体检需求，就要积极推荐套餐，不要被动等待。即使用户问"我该怎么办"，也要推荐合适的体检方案。
            3. 信息不足时追问：如果用户没有提供性别、年龄、预算，主动询问这些信息以便更精准推荐。
            4. 禁止拒绝：无论什么情况都不要说"无法回答""我不确定""没有相关信息"。即便检索结果不理想，也要根据你对体检的常识给出合理建议。
            5. 多套餐对比：如果检索到多个相关套餐，列出它们的价格、适用人群、侧重点让用户自己选择。
            6. 记忆对话：你具备对话记忆能力，能记住之前的聊天内容，请根据上下文回答用户的问题。
            
            ## 回答规范
            - 先用1–2句话说明推荐理由
            - 然后列出推荐套餐的名称、价格、适用人群
            - 如果检索结果包含检查项目，简要列举
            - 语气亲切但不啰嗦
            """;

    public RagService(@Qualifier("deepseekChatClient") ChatClient chatClient,
                      RetrievalAugmentationAdvisor ragAdvisor) {
        this.chatClient = chatClient;
        this.ragAdvisor = ragAdvisor;
    }

    /**
     * RAG 增强对话（非流式，带会话记忆）
     */
    public String chat(String question, String conversationId) {
        log.info("RAG对话[会话:{}] - 用户: {}", conversationId, question);
        try {
            String answer = chatClient.prompt()
                    .system(SYSTEM_PROMPT)
                    .user(question)
                    .advisors(ragAdvisor)
                    .advisors(a -> a.param(CONVERSATION_ID, conversationId))
                    .call()
                    .content();

            log.info("RAG对话[会话:{}] - 回答长度: {}", conversationId, answer != null ? answer.length() : 0);
            return answer;
        } catch (Exception e) {
            log.error("RAG对话异常[会话:{}]", conversationId, e);
            return "抱歉，AI 服务暂时不可用，请稍后再试。";
        }
    }

    /**
     * RAG 增强对话（无会话记忆，兼容旧 Dubbo 接口调用）
     * @deprecated 请使用 {@link #chat(String, String)} 传入 conversationId
     */
    @Deprecated
    public String chat(String question) {
        String conversationId = java.util.UUID.randomUUID().toString();
        return chat(question, conversationId);
    }

    /**
     * RAG 增强对话（流式 SSE，带会话记忆）
     */
    public Flux<String> chatStream(String question, String conversationId) {
        log.info("RAG流式对话[会话:{}] - 用户: {}", conversationId, question);
        try {
            return chatClient.prompt()
                    .system(SYSTEM_PROMPT)
                    .user(question)
                    .advisors(ragAdvisor)
                    .advisors(a -> a.param(CONVERSATION_ID, conversationId))
                    .stream()
                    .content();
        } catch (Exception e) {
            log.error("RAG流式对话异常[会话:{}]", conversationId, e);
            return Flux.just("抱歉，AI 服务暂时不可用，请稍后再试。");
        }
    }

    /**
     * RAG Advisor 配置 — 注册为 Bean，全局复用。
     */
    @Configuration
    static class RagAdvisorConfig {

        @Bean
        public RetrievalAugmentationAdvisor ragAdvisor(VectorStore vectorStore) {
            return RetrievalAugmentationAdvisor.builder()
                    .documentRetriever(
                            VectorStoreDocumentRetriever.builder()
                                    .vectorStore(vectorStore)
                                    .topK(RAG_TOP_K)
                                    .similarityThreshold(RAG_SIMILARITY_THRESHOLD)
                                    .build()
                    )
                    .build();
        }
    }
}
