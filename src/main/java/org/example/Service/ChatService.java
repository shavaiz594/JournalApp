package org.example.Service;

import lombok.extern.slf4j.Slf4j;
import org.bson.types.ObjectId;
import org.example.Enums.IntentType;
import org.example.Utils.HelperClass;
import org.example.entity.JournalEntry;
import org.example.entity.UserEntry;
import org.example.repository.Userrepo;
import org.example.repository.journalrepo;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.memory.ChatMemory;
import org.springframework.ai.chat.model.ChatResponse;
import org.springframework.ai.google.genai.GoogleGenAiChatOptions;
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
    HelperClass helper;
    @Autowired
    private Userrepo userrepo;
    @Autowired
    private IntentClassificationService classificationService;
    @Autowired
    private KeeperTokenUsageService usageService;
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
        usageService.checkDailyLimit(userEntry);
        ObjectId id=userEntry.getId();
        String conversationId=id.toString();
        IntentType intentType=classificationService.classifyQuery(query);
        Flux<ChatResponse>responseFlux;
        if(intentType.equals(IntentType.GENERAL)){
            responseFlux=chatClient
                    .prompt()
                    .system(system -> system
                            .text(GeneralAssistantPrompt)
                    )
                    .user(query)
                    .options(
                            GoogleGenAiChatOptions.builder()
                                    .maxOutputTokens(1000)
                                    .build()
                    )
                    .advisors(advisor->advisor.param(ChatMemory.CONVERSATION_ID,conversationId))
                    .stream()
                    .chatResponse();
        }
        else if(intentType.equals(IntentType.JOURNAL_ASSISTANT)){
            responseFlux=chatClient
                    .prompt()
                    .system(system -> system
                            .text(JournalAssistantPrompt)
                    )
                    .user(query)
                    .options(
                            GoogleGenAiChatOptions.builder()
                                    .maxOutputTokens(1000)
                                    .build()
                    )
                    .advisors(advisor->advisor.param(ChatMemory.CONVERSATION_ID,conversationId))
                    .stream()
                    .chatResponse();
        }
        else {
            String context = helper.getDataFromVectorDb(query, username);
            responseFlux = chatClient
                    .prompt()
                    .system(system -> system
                            .text(JournalAnalysisPrompt)
                            .param("journal_context", context)
                    )
                    .user(query)
                    .options(
                            GoogleGenAiChatOptions.builder()
                                    .maxOutputTokens(1000)
                                    .build()
                    )
                    .advisors(advisor -> advisor.param(ChatMemory.CONVERSATION_ID, conversationId))
                    .stream()
                    .chatResponse();
        }
        return usageService.trackTokenUsage(responseFlux, userEntry);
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
