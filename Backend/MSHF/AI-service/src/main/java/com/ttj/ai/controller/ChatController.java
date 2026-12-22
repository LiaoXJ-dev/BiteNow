package com.ttj.ai.controller;


import com.ttj.ai.model.ChatForm;
import com.ttj.ai.service.ChatAssistant;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/Ai")
@Tag(name = "智能模块")
public class ChatController {


    @Autowired
    ChatAssistant chatAssistant;

    @PostMapping(value = "/AIChat")
    @Operation(summary = "ai对话模块")
    public String chat(@RequestBody ChatForm chatForm){
        String answer = chatAssistant.chat(chatForm.getMemoryId(),chatForm.getMessage());
        return answer;
    }

}
