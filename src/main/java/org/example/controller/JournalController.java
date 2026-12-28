package org.example.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.bson.types.ObjectId;
import org.example.Dto.JournalEntryRequest;
import org.example.Dto.JournalEntryResponse;
import org.example.Dto.JournalScrollResponse;
import org.example.Dto.JournalSearchRequest;
import org.example.Service.Userservice;
import org.example.Service.JournalService;
import org.example.Utils.HelperClass;
import org.example.repository.journalrepo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.*;

@RestController
@RequestMapping("/journal")
@Tag(name = "Journal APIs", description = "Endpoints for managing journal entries")
@SecurityRequirement(name = "Bearer Authentication")
public class JournalController {
    @Autowired
    private JournalService journalService;
    @Autowired
    private Userservice  userservice;
    @Autowired
    private journalrepo journalrepo;
    @Autowired
    private HelperClass helper;
    @GetMapping("/all")
    @Operation(
            summary = "Get all journal entries",
            description = "Retrieves all journal entries belonging to the authenticated user."
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Journal entries retrieved successfully"),
            @ApiResponse(responseCode = "400", description = "Error While retrieving"),
            @ApiResponse(responseCode = "401", description = "Unauthorized - JWT token missing or invalid")
    })
    public ResponseEntity<?> getAll(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size
    ){
        try {
            Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
            String username = authentication.getName();
            JournalScrollResponse response= journalService.getAllJournalEntries(username,page,size);
            return new ResponseEntity<>(response,HttpStatus.OK);
        }catch (Exception e){
            return new ResponseEntity<>(Map.of("message",e.getMessage()),HttpStatus.BAD_REQUEST);
        }
    }

    @PostMapping("/create")
    @Operation(
            summary = "Create journal entry",
            description = "Creates the Journal entry for the authenticated user."
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Journal entry created successfully"),
            @ApiResponse(responseCode = "400", description = "Invalid request or Error While Creating Entry"),
            @ApiResponse(responseCode = "401", description = "Unauthorized - JWT token missing or invalid")
    })
    public ResponseEntity<?> createJournal(@Valid @RequestBody JournalEntryRequest myentry){
        try {
            Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
            String username = authentication.getName();
            JournalEntryResponse response= journalService.saveEntry(myentry, username);
            return new ResponseEntity<>(response, HttpStatus.OK);
        }
        catch (Exception e) {
            return new ResponseEntity<>(Map.of("message","error while saving journal entry!"), HttpStatus.BAD_REQUEST);
        }
    }
    @PutMapping("id/{objectId}")
    @Operation(
            summary = "Updates the Journal entry",
            description = "Updates the journal entry belonging to the authenticated user."
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Journal entry updated successfully"),
            @ApiResponse(responseCode = "400", description = "Invalid request or error while updating Journal Entry"),
            @ApiResponse(responseCode = "401", description = "Unauthorized - JWT token missing or invalid")
    })
    public ResponseEntity<?> updateJournal(@PathVariable String objectId,@Valid @RequestBody JournalEntryRequest myEntry){
        try{
            Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
            String username = authentication.getName();
            ObjectId id=new ObjectId(objectId);
            JournalEntryResponse response= journalService.updateEntry(myEntry,id,username);
            return new ResponseEntity<>(response, HttpStatus.OK);
        }catch (Exception e){
            return new ResponseEntity<>(Map.of("message","Error while updating Journal Entry!"),HttpStatus.BAD_REQUEST);
        }

    }
    @DeleteMapping("id/{objectId}")
    @Operation(
            summary = "Deletes a journal entry",
            description = "Deletes the Journal Entry belonging to the authenticated user."
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Journal entry deleted successfully"),
            @ApiResponse(responseCode = "400", description = "Invalid request or error while deleting Journal entry"),
            @ApiResponse(responseCode = "401", description = "Unauthorized - JWT token missing or invalid")
    })
    public ResponseEntity<?> deleteJournal(@PathVariable String objectId){
        try {
            ObjectId myid = new ObjectId(objectId);
            Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
            String username = authentication.getName();
            journalService.deleteJournalEntry(myid, username);
            helper.deleteJournalFromVectorDb(myid.toString(),username);
            return new ResponseEntity<>(Map.of("message", "journal entry deleted"), HttpStatus.OK);
        }catch (Exception e) {
            return new ResponseEntity<>(Map.of("message","Error while deleting journal entry!"),HttpStatus.BAD_REQUEST);
        }
    }
    @PostMapping("/search")
    @Operation(
            summary = "Search journal entries by keyword and mood",
            description = "Searches the authenticated user's journal entries using the provided search criteria, such as keywords and mood."
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Journal entries matching the search criteria retrieved successfully"),
            @ApiResponse(responseCode = "400", description = "Invalid search request"),
            @ApiResponse(responseCode = "401", description = "Unauthorized - JWT token missing or invalid")
    })
    public ResponseEntity<?> searchJournalEntries(@Valid @RequestBody JournalSearchRequest request,
                                                  @RequestParam(defaultValue = "0") int page,
                                                  @RequestParam(defaultValue = "10") int size){
        try {
            Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
            String username = authentication.getName();
            Pageable pageable = PageRequest.of(page, size);
            JournalScrollResponse response= journalService.searchJournalEntries(username, request,pageable);
            return new ResponseEntity<>(response,HttpStatus.OK);
        }catch (Exception e){
            return new ResponseEntity<>(Map.of("message","No Journal entries found"),HttpStatus.BAD_REQUEST);
        }
    }

}
