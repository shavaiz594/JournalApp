package org.example.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.bson.types.ObjectId;
import org.example.Dto.JournalEntryRequest;
import org.example.Dto.JournalEntryResponse;
import org.example.Dto.JournalSearchRequest;
import org.example.Service.Userservice;
import org.example.Service.JournalService;
import org.example.Utils.Helper_class;
import org.example.entity.JournalEntry;
import org.example.repository.journalrepo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.*;

@RestController
@RequestMapping("/journal")
@Tag(name="JOURNAL APIs")
public class Journalcontroller {
    @Autowired
    private JournalService Journalservice;
    @Autowired
    private Userservice  userservice;
    @Autowired
    private journalrepo journalrepo;
    @Autowired
    private Helper_class helper;
    private Map<Long, JournalEntry> journalentries=new HashMap<>();
    @GetMapping
    @Operation(summary = "Returns all journal entries related to the user")
    public ResponseEntity<?> getAll(){
        try {
            Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
            String username = authentication.getName();
            List<JournalEntryResponse>response=Journalservice.getAllJournalEntries(username);
            return new ResponseEntity<>(response,HttpStatus.OK);
        }catch (Exception e){
            return new ResponseEntity<>(Map.of("message",e.getMessage()),HttpStatus.BAD_REQUEST);
        }
    }

    @PostMapping("/create")
    @Operation(summary="Creates a Journal Entry for the User")
    public ResponseEntity<?> createJournal(@RequestBody JournalEntryRequest myentry){
        try {
            Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
            String username = authentication.getName();
            JournalEntryResponse response=Journalservice.saveEntry(myentry, username);
            return new ResponseEntity<>(response, HttpStatus.OK);
        }
        catch (Exception e) {
            return new ResponseEntity<>(Map.of("message","error while saving journal entry!"), HttpStatus.BAD_REQUEST);
        }
    }
    @PutMapping("id/{objectId}")
    @Operation(summary = "Updates the Journal entry for the user")
    public ResponseEntity<?> updateJournal(@PathVariable String objectId,@RequestBody JournalEntryRequest myEntry){
        try{
            Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
            String username = authentication.getName();
            ObjectId id=new ObjectId(objectId);
            JournalEntryResponse response=Journalservice.updateEntry(myEntry,id,username);
            return new ResponseEntity<>(response, HttpStatus.OK);
        }catch (Exception e){
            return new ResponseEntity<>(Map.of("message","Error while updating Journal Entry!"),HttpStatus.BAD_REQUEST);
        }

    }
    @DeleteMapping("id/{objectId}")
    @Operation(summary = "Deletes the Journal entry")
    public ResponseEntity<?> deleteJournal(@PathVariable String objectId){
        try {
            ObjectId myid = new ObjectId(objectId);
            Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
            String username = authentication.getName();
            Journalservice.deleteJournalEntry(myid, username);
            helper.deleteJournalFromVectorDb(myid.toString(),username);
            return new ResponseEntity<>(Map.of("message", "journal entry deleted"), HttpStatus.OK);
        }catch (Exception e) {
            return new ResponseEntity<>(Map.of("message","Error while deleting journal entry!"),HttpStatus.BAD_REQUEST);
        }
    }
    @PostMapping("/search")
    public ResponseEntity<?> searchJournalEntries(@RequestBody JournalSearchRequest request){
        try {
            Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
            String username = authentication.getName();
            List<JournalEntryResponse>response=Journalservice.searchJournalEntries(username, request);
            return new ResponseEntity<>(response,HttpStatus.OK);
        }catch (Exception e){
            return new ResponseEntity<>(Map.of("message","No Journal entries found"),HttpStatus.BAD_REQUEST);
        }
    }

}
