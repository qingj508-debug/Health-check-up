package com.qinlin.config;

import io.milvus.client.MilvusServiceClient;
import io.milvus.param.ConnectParam;
import jakarta.annotation.PreDestroy;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.embedding.EmbeddingModel;
import org.springframework.ai.vectorstore.milvus.MilvusVectorStore;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Milvus 向量数据库配置。
 * <p>
 * MilvusServiceClient 提取为独立 Bean 并在容器销毁时关闭连接，
 * 避免连接泄漏。
 */
@Slf4j
@Configuration
public class MilvusVectorStoreConfig {

    @Value("${spring.ai.milvus.client.host}")
    private String host;

    @Value("${spring.ai.milvus.client.port}")
    private int port;

    @Value("${spring.ai.milvus.database-name}")
    private String databaseName;

    @Value("${spring.ai.milvus.collection-name}")
    private String collectionName;

    @Value("${spring.ai.milvus.embedding-dimension}")
    private int embeddingDimension;

    @Value("${spring.ai.milvus.initialize-schema:true}")
    private boolean initializeSchema;

    private MilvusServiceClient milvusClient;

    @Bean
    public MilvusServiceClient milvusServiceClient() {
        milvusClient = new MilvusServiceClient(
                ConnectParam.newBuilder()
                        .withHost(host)
                        .withPort(port)
                        .build()
        );
        log.info("Milvus 客户端已创建 ({}:{})", host, port);
        return milvusClient;
    }

    @Bean
    public MilvusVectorStore milvusVectorStore(MilvusServiceClient milvusClient,
                                                @Qualifier("ollamaEmbeddingModel") EmbeddingModel embeddingModel) {
        return MilvusVectorStore.builder(milvusClient, embeddingModel)
                .databaseName(databaseName)
                .collectionName(collectionName)
                .embeddingDimension(embeddingDimension)
                .initializeSchema(initializeSchema)
                .build();
    }

    @PreDestroy
    public void close() {
        if (milvusClient != null) {
            milvusClient.close();
            log.info("Milvus 客户端连接已关闭");
        }
    }
}
