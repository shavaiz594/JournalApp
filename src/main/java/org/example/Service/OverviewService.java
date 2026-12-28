package org.example.Service;
import org.bson.types.ObjectId;
import org.example.Dto.JournalEntryResponse;
import org.example.Dto.OverviewResponseDto;
import org.example.Exception.UsernameNotFoundException;
import org.example.entity.JournalEntry;
import org.example.entity.UserEntry;
import org.example.repository.Userrepo;
import org.example.repository.journalrepo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class OverviewService {
    @Autowired
    private journalrepo journalrepo;
    @Autowired
    private Userrepo userrepo;
    @Autowired
    private ChatService chatService;
    @Cacheable(value = "overview", key = "#username")
    public OverviewResponseDto getOverview(String username) {
        UserEntry user=userrepo.findByUsername(username);
        if (user == null) {
            throw new UsernameNotFoundException("Username not found");
        }
        ObjectId id=user.getId();
        JournalEntry entry=journalrepo.findFirstByUserIdOrderByDateDesc(id).orElse(null);
        if(entry==null){
            return null;
        }
        OverviewResponseDto overviewResponseDto=new OverviewResponseDto();
        JournalEntryResponse journalEntryResponse=new JournalEntryResponse();
        journalEntryResponse.setMood(entry.getMood());
        journalEntryResponse.setDate(entry.getDate());
        journalEntryResponse.setContent(entry.getContent());
        journalEntryResponse.setId(entry.getId().toString());
        journalEntryResponse.setName(entry.getName());
        long count=journalrepo.countByUserId(id);
        String reflections=chatService.getReflections(id);
        overviewResponseDto.setAiReflection(reflections);
        overviewResponseDto.setCount(count);
        overviewResponseDto.setRecentEntry(journalEntryResponse);
        overviewResponseDto.setRecentMood(entry.getMood());
        overviewResponseDto.setFullName(user.getFullName());
        return overviewResponseDto;
    }
}
