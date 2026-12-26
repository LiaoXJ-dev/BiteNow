package com.ttj.ai.service;


import dev.langchain4j.service.ChatMemoryAccess;
import dev.langchain4j.service.MemoryId;
import dev.langchain4j.service.SystemMessage;
import dev.langchain4j.service.UserMessage;
import dev.langchain4j.service.spring.AiService;

import static dev.langchain4j.service.spring.AiServiceWiringMode.EXPLICIT;


@AiService(
        wiringMode = EXPLICIT,
        chatModel = "ollamaChatModel",
        chatMemoryProvider = "chatMemoryProvider",
        tools = "aiTools", // 配置工具
        contentRetriever = "contentRetriever"

)
public interface ChatAssistant extends ChatMemoryAccess {

    // 给ai设定角色
    @SystemMessage(fromResource = "prompt/system-base.txt")
    String chat(@MemoryId int memoryId, @UserMessage String userMessage);

}
