package org.example.Utils;

import lombok.extern.slf4j.Slf4j;
import org.example.entity.JournalEntry;
import org.example.entity.UserEntry;
import org.example.repository.Userrepo;
import org.springframework.ai.document.Document;
import org.springframework.ai.vectorstore.SearchRequest;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;

@Component
@Slf4j
public class Helper_class {
    @Autowired
    VectorStore vectorStore;
    @Autowired
    private Userrepo userrepo;
    public void saveDataToVectorDb(JournalEntry journalentry, String username) {
        UserEntry user=userrepo.findByUsername(username);
        String content= """
                name:%s
                content:%s
                date:%s
                """.formatted(journalentry.getName(),journalentry.getContent(),journalentry.getDate());
        Document document=new Document(
                content,
                Map.of("journalentry",journalentry.getId().toString(),"userid",user.getId().toString())
        );
        vectorStore.add(List.of(document));
    }
    public String getDataFromVectorDb(String content,String username){
        UserEntry user=userrepo.findByUsername(username);
        SearchRequest searchRequest = SearchRequest.builder().query(content).topK(5)
                .filterExpression("userid == '"+user.getId().toString()+"'").build();
        List<Document> documents=this.vectorStore.similaritySearch(searchRequest);
        List<String>documentlist=documents.stream().map(Document::getText).toList();
        String contextdata=String.join(",",documentlist);
        log.info("context data:{}",contextdata);
        return contextdata;
    }
    public void deleteJournalFromVectorDb(String journalId, String username) {
        UserEntry user=userrepo.findByUsername(username);
        String filter = "userid == '" + user.getId().toString() +
                "' AND journalentry == '" + journalId + "'";

        vectorStore.delete(filter);
    }
}
