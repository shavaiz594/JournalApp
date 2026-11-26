package org.example.Service;

import lombok.extern.slf4j.Slf4j;
import org.bson.types.ObjectId;
import org.example.Enums.IntentType;
import org.example.Enums.Sentiment;
import org.example.Utils.Helper_class;
import org.example.entity.JournalEntry;
import org.example.entity.UserEntry;
import org.example.repository.Userrepo;
import org.example.repository.journalrepo;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.memory.ChatMemory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;

import java.util.List;

@Service
@Slf4j
public class ChatService {
    @Autowired
    Helper_class helper;
    @Autowired
    private Userrepo userrepo;
    @Autowired
    private IntentClassificationService classificationService;
    @Autowired
    private journalrepo journalrepo;
    @Autowired
    @Value("classpath:/Prompts/GeneralAssistantPrompt.st")
    private Resource GeneralAssistantPrompt;
    @Value("classpath:/Prompts/JournalAssistantPrompt.st")
    private Resource JournalAssistantPrompt;
    @Value("classpath:/Prompts/JournalAnalysisPrompt.st")
    private Resource JournalAnalysisPrompt;
    @Value("classpath:/Prompts/ReflectionsPrompt.st")
    private Resource ReflectionsPrompt;
    @Value("classpath:/Prompts/MonthlyReflectionsPrompt.st")
    private Resource MonthlyReflectionsPrompt;
    private final ChatClient chatClient;
    private final ChatClient reflectionChatClient;

    public ChatService(
            ChatClient chatClient,
            @Qualifier("reflectionChatClient") ChatClient reflectionChatClient) {

        this.chatClient = chatClient;
        this.reflectionChatClient = reflectionChatClient;
    }
    public Flux<String> askEchoInk(String query, String username){
        UserEntry userEntry=userrepo.findByUsername(username);
        if(userEntry==null){
            throw new RuntimeException("User not found");
        }
        ObjectId id=userEntry.getId();
        String conversationId=id.toString();
        if(classificationService.classifyQuery(query).equals(IntentType.GENERAL)){
            return chatClient
                    .prompt()
                    .system(system -> system
                            .text(GeneralAssistantPrompt)
                    )
                    .user(query)
                    .advisors(advisor->advisor.param(ChatMemory.CONVERSATION_ID,conversationId))
                    .stream()
                    .content();
        }
        if(classificationService.classifyQuery(query).equals(IntentType.JOURNAL_ASSISTANT)){
            return chatClient
                    .prompt()
                    .system(system -> system
                            .text(JournalAssistantPrompt)
                    )
                    .user(query)
                    .advisors(advisor->advisor.param(ChatMemory.CONVERSATION_ID,conversationId))
                    .stream()
                    .content();
        }
        String context= helper.getdatafromvectordb(query,username);
        return chatClient
                .prompt()
                .system(system -> system
                        .text(JournalAnalysisPrompt)
                        .param("journal_context", context)
                )
                .user(query)
                .advisors(advisor->advisor.param(ChatMemory.CONVERSATION_ID,conversationId))
                .stream()
                .content();
    }
    public String getReflections(ObjectId userId){
        List<JournalEntry> entries=journalrepo.findTop4ByUserIdOrderByDateDesc(userId);
        StringBuilder journalContext=new StringBuilder();
        for(JournalEntry entry:entries){
            journalContext.append("Title: ")
                    .append(entry.getName())
                    .append("\nMood: ")
                    .append(entry.getMood())
                    .append("\nDate: ")
                    .append(entry.getDate())
                    .append("\nContent: ")
                    .append(entry.getContent())
                    .append("\n\n");
        }
        String context=journalContext.toString();
        try {
            return reflectionChatClient
                    .prompt()
                    .system(system ->
                            system.text(ReflectionsPrompt)
                                    .param("journalContext",context))
                    .user("Generate a reflection based on the journal context provided.")
                    .call()
                    .content();

        } catch (Exception e) {
            e.printStackTrace();
            throw new RuntimeException("Failed to generate content", e);
        }
    }
    public String getMonthlyReflections(String context,String monthTitle){
        try {
            return reflectionChatClient
                    .prompt()
                    .system(
                            system ->
                                    system.text(MonthlyReflectionsPrompt)
                                            .param("monthTitle", monthTitle)
                                            .param("journalContext", context)
                    )
                    .user("Write my monthly reflection.")
                    .call()
                    .content();
        }catch (Exception e){
            throw new RuntimeException("Failed to generate content", e);
        }
    }
}
