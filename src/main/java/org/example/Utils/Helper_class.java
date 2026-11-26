package org.example.Utils;

import lombok.extern.slf4j.Slf4j;
import org.example.entity.JournalEntry;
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
    public void savedatatovectordb(JournalEntry journalentry, String username) {
        Document document=new Document(
                journalentry.getContent(),
                Map.of("journalentry",journalentry.getId(),"userid",username)
        );
        vectorStore.add(List.of(document));
    }
    public String getdatafromvectordb(String content,String username){
        SearchRequest searchRequest = SearchRequest.builder().query(content).topK(5)
                .filterExpression("userid == '"+username+"'").build();
        List<Document> documents=this.vectorStore.similaritySearch(searchRequest);
        List<String>documentlist=documents.stream().map(Document::getText).toList();
        String contextdata=String.join(",",documentlist);
        log.info("context data:{}",contextdata);
        return contextdata;
    }
}
