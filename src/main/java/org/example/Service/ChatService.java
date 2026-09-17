package org.example.Service;

import lombok.extern.slf4j.Slf4j;
import org.example.Enums.Sentiment;
import org.example.Utils.Helper_class;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;

@Service
@Slf4j
public class ChatService {
    @Autowired
    Helper_class helper;
    @Value("classpath:/Prompts/LLM-prompts.st")
    private Resource systemmessage;
    private final ChatClient chatClient;
    public ChatService(ChatClient chatClient) {
        this.chatClient = chatClient;
    }
    public Sentiment getmoodfromLLM(String content){
        return chatClient.prompt().user("""
                    You are a sentiment classifier for a journal application.
                    
                    Determine the sentiment of this journal entry.

                    Journal entry:
                    %s
                    """.formatted(content)).call().entity(Sentiment.class);
    }
    public Flux<String> askechoink(String query, String username){
        String contextuality=helper.getdatafromvectordb(query,username);
        return this.chatClient.prompt()
                .system(system->system.text(this.systemmessage)
                        .param("contextdata",contextuality)).user(query).stream().content();
    }
}
