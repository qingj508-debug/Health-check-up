/**
 * AI 健康助手 - 右下角悬浮弹窗 JS（支持流式 + 会话记忆）
 * 依赖: axios（页面已加载）
 */
(function () {
    'use strict';

    // ========== 配置 ==========
    var AI_BASE_URL = 'http://localhost:8088/api/ai';
    var CHAT_URL = AI_BASE_URL + '/chat';
    var STREAM_URL = AI_BASE_URL + '/chat/stream';
    var conversationId = generateUuid(); // 前端生成，每次开新对话重新生成

    function generateUuid() {
        return 'xxxxxxxx-xxxx-4xxx-yxxx-xxxxxxxxxxxx'.replace(/[xy]/g, function (c) {
            var r = Math.random() * 16 | 0;
            var v = c === 'x' ? r : (r & 0x3 | 0x8);
            return v.toString(16);
        });
    }

    // ========== 创建 DOM ==========
    var chatBtn = document.createElement('button');
    chatBtn.className = 'ai-chat-btn';
    chatBtn.title = 'AI 健康助手';
    chatBtn.innerHTML = '<i class="fa fa-comments"></i>';

    var chatPanel = document.createElement('div');
    chatPanel.className = 'ai-chat-panel';
    chatPanel.id = 'aiChatPanel';
    chatPanel.style.display = 'none';
    chatPanel.innerHTML =
        '<div class="ai-chat-header">' +
        '  <span><i class="fa fa-robot"></i>&nbsp; AI 健康助手</span>' +
        '  <div style="display:flex;align-items:center;gap:8px">' +
        '    <button class="ai-new-chat-btn" id="aiNewChat" title="新对话">+ 新对话</button>' +
        '    <button class="ai-close-btn" id="aiChatClose">✕</button>' +
        '  </div>' +
        '</div>' +
        '<div class="ai-chat-messages" id="aiChatMessages">' +
        '  <div class="ai-message ai-message-bot">' +
        '    👋 您好！我是AI健康助手。<br>可以问我关于体检套餐、检查项目、价格等方面的问题哦～' +
        '  </div>' +
        '</div>' +
        '<div class="ai-chat-input-area">' +
        '  <input type="text" id="aiChatInput" placeholder="输入您的问题…" maxlength="500">' +
        '  <button id="aiChatSend">发送</button>' +
        '</div>';

    document.body.appendChild(chatBtn);
    document.body.appendChild(chatPanel);

    // ========== 事件绑定 ==========
    chatBtn.addEventListener('click', togglePanel);
    document.getElementById('aiChatClose').addEventListener('click', togglePanel);
    document.getElementById('aiNewChat').addEventListener('click', newConversation);
    document.getElementById('aiChatSend').addEventListener('click', sendMessage);
    document.getElementById('aiChatInput').addEventListener('keydown', function (e) {
        if (e.key === 'Enter') sendMessage();
    });

    // ========== 功能函数 ==========
    function togglePanel() {
        var panel = document.getElementById('aiChatPanel');
        if (panel.style.display === 'none') {
            panel.style.display = 'flex';
            document.getElementById('aiChatInput').focus();
        } else {
            panel.style.display = 'none';
        }
    }

    function newConversation() {
        conversationId = generateUuid(); // 重新生成 UUID，开启全新会话
        var container = document.getElementById('aiChatMessages');
        container.innerHTML = '';
        addMessage('👋 已开启新对话～有什么可以帮您的？', 'bot');
    }

    function sendMessage() {
        var input = document.getElementById('aiChatInput');
        var question = input.value.trim();
        if (!question) return;

        addMessage(question, 'user');
        input.value = '';
        input.focus();

        // 创建流式回答容器
        var container = document.getElementById('aiChatMessages');
        var botDiv = document.createElement('div');
        botDiv.className = 'ai-message ai-message-bot ai-streaming';
        botDiv.id = 'stream-' + Date.now();
        container.appendChild(botDiv);
        container.scrollTop = container.scrollHeight;

        // 使用流式 SSE 接口
        var body = { question: question };
        if (conversationId) body.conversationId = conversationId;

        fetch(STREAM_URL, {
            method: 'POST',
            headers: { 'Content-Type': 'application/json' },
            body: JSON.stringify(body)
        }).then(function (response) {
            if (!response.ok) throw new Error('HTTP ' + response.status);
            var reader = response.body.getReader();
            var decoder = new TextDecoder();
            var fullText = '';

            function read() {
                reader.read().then(function (result) {
                    if (result.done) {
                        botDiv.classList.remove('ai-streaming');
                        return;
                    }
                    // SSE 格式: "data:xxx\n\n" -> 去掉 "data:" 前缀
                    var raw = decoder.decode(result.value, { stream: true });
                    var chunks = raw.split('\n');
                    for (var i = 0; i < chunks.length; i++) {
                        var line = chunks[i];
                        if (line.startsWith('data:')) {
                            fullText += line.substring(5);
                        } else if (line.trim() !== '') {
                            fullText += line;
                        }
                    }
                    botDiv.innerHTML = escapeHtml(fullText).replace(/\n/g, '<br>');
                    container.scrollTop = container.scrollHeight;
                    read();
                }).catch(function () {
                    botDiv.classList.remove('ai-streaming');
                });
            }
            read();
        }).catch(function () {
            botDiv.classList.remove('ai-streaming');
            // 流式失败降级为非流式
            botDiv.innerHTML = '<i>（流式连接失败，切换到普通模式...）</i>';
            fallbackChat(question, botDiv);
        });
    }

    /** 降级：非流式普通请求 */
    function fallbackChat(question, botDiv) {
        var body = { question: question };
        if (conversationId) body.conversationId = conversationId;

        axios.post(CHAT_URL, body)
            .then(function (res) {
                if (res.data && res.data.flag) {
                    botDiv.innerHTML = escapeHtml(res.data.data).replace(/\n/g, '<br>');
                    // 保存服务端返回的 conversationId
                    if (res.data.conversationId) {
                        conversationId = res.data.conversationId;
                    }
                } else {
                    botDiv.innerHTML = '抱歉：' + (res.data && res.data.message || '未知错误');
                }
            })
            .catch(function () {
                botDiv.innerHTML = '😞 抱歉，AI 服务连接失败。<br>请确保 <b>health_ai</b> 模块已启动（端口 8088）。';
            });
    }

    function addMessage(text, type) {
        var container = document.getElementById('aiChatMessages');
        var div = document.createElement('div');
        div.className = 'ai-message ai-message-' + type;
        div.innerHTML = escapeHtml(text).replace(/\n/g, '<br>');
        container.appendChild(div);
        container.scrollTop = container.scrollHeight;
    }

    function escapeHtml(str) {
        var d = document.createElement('div');
        d.textContent = str;
        return d.innerHTML;
    }
})();
