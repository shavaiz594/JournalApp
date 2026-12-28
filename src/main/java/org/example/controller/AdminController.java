package org.example.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.example.Cache.AppCache;
import org.example.Service.Userservice;
import org.example.entity.UserEntry;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/admin")
@Tag(name = "Admin APIs", description = "Administrative endpoints for user management, administrator creation, and application cache operations"
)
@SecurityRequirement(name = "Bearer Authentication")
public class AdminController {
    @Autowired
    private Userservice userservice;
    @Autowired
    private AppCache appcache;
    @GetMapping("/allusers")
    @Operation(
            summary = "Get all users",
            description = "Retrieves the list of registered users for administrative purposes."
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Users retrieved successfully"),
            @ApiResponse(responseCode = "404", description = "No users found"),
            @ApiResponse(responseCode = "401", description = "Unauthorized"),
            @ApiResponse(responseCode = "403", description = "Admin access forbidden")
    })
    public ResponseEntity<?> getAllUsers(){
        List<UserEntry> all=userservice.getAll();
        if(all!=null){
            return new ResponseEntity<>(all, HttpStatus.OK);
        }
        return new ResponseEntity<>(HttpStatus.NOT_FOUND);
    }
    @PostMapping("/create")
    @Operation(
            summary = "Create an administrator",
            description = "Creates a new administrator account with the provided user details."
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Administrator created successfully"),
            @ApiResponse(responseCode = "400", description = "Invalid user details"),
            @ApiResponse(responseCode = "403", description = "Admin access forbidden")
    })
    public void createAdminUser(@RequestBody UserEntry userEntry){
        userservice.saveAdmin(userEntry);
    }
    @GetMapping("/clear-cache")
    public void clearCache(){
        appcache.init();
    }

}
