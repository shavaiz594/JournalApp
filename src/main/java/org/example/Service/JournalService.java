package org.example.Service;
import org.bson.types.ObjectId;
import org.example.Dto.JournalEntryRequest;
import org.example.Dto.JournalEntryResponse;
import org.example.Dto.JournalScrollResponse;
import org.example.Dto.JournalSearchRequest;
import org.example.Enums.Sentiment;
import org.example.Exception.UsernameNotFoundException;
import org.example.Utils.HelperClass;
import org.example.entity.JournalEntry;
import org.example.entity.UserEntry;
import org.example.repository.journalrepo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Slice;
import org.springframework.data.domain.Sort;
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
    HelperClass helper;
    @Autowired
    private journalrepo journalrepo;
    @Autowired
    private OverviewCacheService overviewCacheService;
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
                throw new UsernameNotFoundException("Username not found");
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
            helper.saveDataToVectorDb(journalentry,username);
            JournalEntryResponse response=new JournalEntryResponse();
            response.setDate(saved.getDate());
            response.setMood(saved.getMood());
            response.setName(saved.getName());
            response.setContent(saved.getContent());
            response.setId(saved.getId().toString());
            overviewCacheService.evictOverview(username);
            return response;
        }
        catch (Exception e){
            System.out.println(e);
            throw new RuntimeException("Error saving Journal entry");
        }

    }
    public JournalEntryResponse updateEntry(JournalEntryRequest entry,ObjectId id,String username) {
        UserEntry user = userservice.findByUsername(username);
        if (user == null) {
            throw new UsernameNotFoundException("Username not found");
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
   public JournalScrollResponse getAllJournalEntries(String username,int page,int size){
        UserEntry user = userservice.findByUsername(username);
       if (user == null) {
           throw new UsernameNotFoundException("Username not found");
       }
       Sort sort = Sort.by(Sort.Direction.DESC, "date")
               .and(Sort.by(Sort.Direction.DESC, "id"));
        Pageable pageable = PageRequest.of(
                page,
                size,
                sort
        );
        Slice<JournalEntry> entries =
               journalrepo.findByUserId(user.getId(), pageable);
        if (entries.isEmpty()) {
            return new JournalScrollResponse(
                    List.of(),
                    false
            );
        }
        List<JournalEntryResponse> responses= entries.stream().map(entry->{
            JournalEntryResponse response=new JournalEntryResponse();
            response.setDate(entry.getDate());
            response.setMood(entry.getMood());
            response.setName(entry.getName());
            response.setContent(entry.getContent());
            response.setId(entry.getId().toString());
            return response;
        }).toList();
        return new JournalScrollResponse(responses, true);
   }
    public void  deleteJournalEntry(ObjectId id, String username) {
        UserEntry user=userservice.findByUsername(username);
        if (user == null) {
            throw new UsernameNotFoundException("Username not found");
        }
        JournalEntry journalentry = journalrepo.findById(id).orElse(null);
        if (journalentry == null) {
            throw new RuntimeException("Journal entry not found");
        }
        if(!journalentry.getUserId().equals(user.getId())){
            throw new RuntimeException("You are not the same user");
        }
        journalrepo.deleteById(id);
        overviewCacheService.evictOverview(username);
    }
    public JournalScrollResponse searchJournalEntries(String username, JournalSearchRequest request,Pageable pageable){
        UserEntry user=userservice.findByUsername(username);
        if (user == null) {
            throw new UsernameNotFoundException("Username not found");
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
        Sort sort = Sort.by(Sort.Direction.DESC, "date")
                .and(Sort.by(Sort.Direction.DESC, "id"));
        Pageable sortedPageable=PageRequest.of(pageable.getPageNumber(),pageable.getPageSize(),sort);
        query.with(sort);
        query.skip(sortedPageable.getOffset());
        query.limit(sortedPageable.getPageSize() + 1);

        List<JournalEntry> entries=mongoTemplate.find(query, JournalEntry.class);
        if (entries.isEmpty()) {
            return new JournalScrollResponse(
                    List.of(),
                    false
            );
        }
        boolean hasNext =
                entries.size() > sortedPageable.getPageSize();
        if (hasNext) {
            entries.remove(entries.size() - 1);
        }
        List<JournalEntryResponse>responses= entries.stream().map(entry->{
            JournalEntryResponse response=new JournalEntryResponse();
            response.setDate(entry.getDate());
            response.setMood(entry.getMood());
            response.setName(entry.getName());
            response.setContent(entry.getContent());
            response.setId(entry.getId().toString());
            return response;
        }).toList();
        return new JournalScrollResponse(responses, true);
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
