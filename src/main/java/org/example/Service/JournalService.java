package org.example.Service;
import org.bson.types.ObjectId;
import org.example.Dto.JournalEntryRequest;
import org.example.Dto.JournalEntryResponse;
import org.example.Dto.JournalSearchRequest;
import org.example.Enums.Sentiment;
import org.example.Utils.Helper_class;
import org.example.entity.JournalEntry;
import org.example.entity.UserEntry;
import org.example.repository.journalrepo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Service
public class JournalService {
    @Autowired
    private IntentClassificationService classificationService;
    @Autowired
    Helper_class helper;
    @Autowired
    ChatService chatService;
    @Autowired
    private journalrepo journalrepo;
    @Autowired
    private Userservice userservice;
    @Autowired
    private MongoTemplate mongoTemplate;
    private String buildTitleRegex(String title) {
        StringBuilder regex = new StringBuilder();

        for (char c : title.trim().toCharArray()) {
            if (Character.isWhitespace(c) || c == '-') {
                continue;
            }

            if ("\\.[]{}()*+?^$|".indexOf(c) >= 0) {
                regex.append('\\');
            }

            regex.append(c).append("[\\s-]*");
        }

        return regex.toString();
    }
    @Transactional
    public JournalEntryResponse saveEntry(JournalEntryRequest journalentry1, String username) {
        try {
            UserEntry user = userservice.findByUsername(username);
            if (user == null) {
                throw new RuntimeException("User not found");
            }
            JournalEntry journalentry = new JournalEntry();
            System.out.println("User from DB = " + user);
            Sentiment mood=classificationService.classifyMood(journalentry1.getContent());
            journalentry.setMood(mood);
            journalentry.setDate(LocalDateTime.now());
            journalentry.setName(journalentry1.getName());
            journalentry.setContent(journalentry1.getContent());
            journalentry.setUserId(user.getId());
            JournalEntry saved = journalrepo.save(journalentry);
            helper.savedatatovectordb(journalentry,username);
            JournalEntryResponse response=new JournalEntryResponse();
            response.setDate(saved.getDate());
            response.setMood(saved.getMood());
            response.setName(saved.getName());
            response.setContent(saved.getContent());
            response.setId(saved.getUserId().toString());
            return response;
        }
        catch (Exception e){
            System.out.println(e);
            throw new RuntimeException("Error saving entry");
        }

    }
    public JournalEntryResponse updateEntry(JournalEntryRequest entry,ObjectId id,String username) {
        UserEntry user = userservice.findByUsername(username);
        if (user == null) {
            throw new RuntimeException("Username not found");
        }
        ObjectId userid=user.getId();
        JournalEntry journalentry = journalrepo.findById(id).orElse(null);
        if (journalentry == null) {
            throw new RuntimeException("Journal entry not found");
        }
        if(!journalentry.getUserId().equals(userid)){
            throw new RuntimeException("You are not the same user");
        }
        Sentiment mood=classificationService.classifyMood(entry.getContent());
        journalentry.setName(entry.getName());
        journalentry.setContent(entry.getContent());
        journalentry.setDate(LocalDateTime.now());
        journalentry.setMood(mood);
        JournalEntry entry1=journalrepo.save(journalentry);
        JournalEntryResponse response=new JournalEntryResponse();
        response.setDate(entry1.getDate());
        response.setMood(entry1.getMood());
        response.setName(entry1.getName());
        response.setContent(entry1.getContent());
        response.setId(entry1.getUserId().toString());
        return response;
    }
   public List<JournalEntryResponse>getAllJournalEntries(String username){
        UserEntry user = userservice.findByUsername(username);
        if (user == null) {
            throw new RuntimeException("Username not found");
        }
        List<JournalEntry>entries=journalrepo.findByUserId(user.getId());
        if(entries==null){
            return java.util.List.of();
        }
        return entries.stream().map(entry->{
            JournalEntryResponse response=new JournalEntryResponse();
            response.setDate(entry.getDate());
            response.setMood(entry.getMood());
            response.setName(entry.getName());
            response.setContent(entry.getContent());
            response.setId(entry.getId().toString());
            return response;
        }).toList();
   }
    public void  deleteJournalEntry(ObjectId id, String username) {
        UserEntry user=userservice.findByUsername(username);
        if(user==null){
            throw new RuntimeException("User not found");
        }
        System.out.println("Deleting journal ID: " + id);

        boolean existsBefore = journalrepo.existsById(id);
        System.out.println("Exists before deletion: " + existsBefore);

        journalrepo.deleteById(id);

        boolean existsAfter = journalrepo.existsById(id);
        System.out.println("Exists after deletion: " + existsAfter);
    }
    public List<JournalEntryResponse> searchJournalEntries(String username, JournalSearchRequest request){
        UserEntry user=userservice.findByUsername(username);
        if (user == null) {
            throw new RuntimeException("Username not found");
        }
        ObjectId userId=user.getId();
        Query query=new Query();
        query.addCriteria(Criteria.where("userId").is(userId));
        if(request.getMood()!=null && !request.getMood().isEmpty()){
            query.addCriteria(Criteria.where("mood").is(request.getMood()));
        }
        if(request.getName()!=null && !request.getName().isEmpty()){
            query.addCriteria(Criteria.where("name").regex(buildTitleRegex(request.getName()),"i"));
        }
        List<JournalEntry> entries=mongoTemplate.find(query, JournalEntry.class);
        if(entries==null){
            return java.util.List.of();
        }
        return entries.stream().map(entry->{
            JournalEntryResponse response=new JournalEntryResponse();
            response.setDate(entry.getDate());
            response.setMood(entry.getMood());
            response.setName(entry.getName());
            response.setContent(entry.getContent());
            response.setId(entry.getId().toString());
            return response;
        }).toList();
    }
    public List<JournalEntry>findByDateRange(ObjectId userId, LocalDate startDate, LocalDate endDate){
        Query query = new Query();

        query.addCriteria(
                Criteria.where("userId").is(userId)
                        .and("date").gte(startDate).lt(endDate)
        );

        return mongoTemplate.find(query, JournalEntry.class);
    }
}
