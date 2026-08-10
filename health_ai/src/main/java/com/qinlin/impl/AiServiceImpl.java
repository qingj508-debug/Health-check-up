package com.qinlin.impl;

import com.qinlin.service.AiService;
import com.qinlin.service.RagService;
import org.apache.dubbo.config.annotation.DubboService;
import org.springframework.beans.factory.annotation.Autowired;

/**
 * AI 对话 Dubbo 实现 (Dubbo 3.x 注解)
 */
@DubboService(interfaceClass = AiService.class)
public class AiServiceImpl implements AiService {

    @Autowired
    private RagService ragService;

    @Override
    public String chat(String question, String conversationId) {
        return ragService.chat(question, conversationId);
    }

    @Override
    @Deprecated
    public String chat(String question) {
        return ragService.chat(question);
    }
}
