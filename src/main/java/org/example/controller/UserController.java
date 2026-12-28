package org.example.controller;

import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import jakarta.validation.Valid;
import org.example.Dto.*;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.example.Service.OverviewService;
import org.example.Service.TokenBlackListService;
import org.example.Service.Userservice;
import org.example.Utils.JwtUtil;
import org.example.entity.UserEntry;
import org.example.repository.Userrepo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/User")
@Tag(name = "User APIs", description = "Endpoints for user profile management, account settings, dashboard overview, and preferences"
)
@SecurityRequirement(name = "Bearer Authentication")
public class UserController {
    @Autowired
    private Userservice userservice;
    @Autowired
    private Userrepo userrepo;
    @Autowired
    private OverviewService overviewService;
    @Autowired
    private JwtUtil jwtutil;
    @Autowired
    private TokenBlackListService blacklistService;
    @PostMapping("/auth/logout")
    @Operation(
            summary = "Logout user",
            description = "Logs out the authenticated user by revoking the current JWT token and adding it to the token blacklist."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "User logged out successfully"),
            @ApiResponse(responseCode = "401", description = "Unauthorized - JWT is missing, invalid, or expired"),
            @ApiResponse(responseCode = "500", description = "Internal server error while processing logout")
    })
    public ResponseEntity<?> logout(@RequestHeader(
            value = "Authorization",
            required = false
    ) String authorization) {
        try{
            if(authorization == null && !authorization.startsWith("Bearer ")){
                return new ResponseEntity<>(Map.of("message","Jwt is missing"),HttpStatus.UNAUTHORIZED);
            }
            String token = authorization.substring(7);
            blacklistService.revokeToken(token);
            return new ResponseEntity<>(HttpStatus.OK);
        }catch(Exception e){
            return new ResponseEntity<>(Map.of("message","Error while logging out,please try again later."),HttpStatus.UNAUTHORIZED);
        }
    }
    @PostMapping("/update/profile")
    @Operation(
            summary = "Update user profile",
            description = "Updates the authenticated user's profile details, including username, and returns a refreshed JWT."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Profile updated successfully and new JWT issued"),
            @ApiResponse(responseCode = "400", description = "Invalid profile details or update failed"),
            @ApiResponse(responseCode = "401", description = "Unauthorized")
    })
    public ResponseEntity<?> updateUser(@Valid @RequestBody UpdateUserEntryRequest userEntry) {
        try {
            Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
            String username = authentication.getName();
            userservice.updateEntry(userEntry,username);
            String jwt=jwtutil.generateToken(userEntry.getUsername());
            return new ResponseEntity<>(Map.of("message", "User details successfully updated","jwt",jwt), HttpStatus.OK);
        }catch (Exception e){
            return new ResponseEntity<>(Map.of("message",e.getMessage()),HttpStatus.BAD_REQUEST);
        }
    }
    @PostMapping("/update/password")
    @Operation(
            summary = "Update user password",
            description = "Changes the password of the currently authenticated user."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Password updated successfully"),
            @ApiResponse(responseCode = "400", description = "Invalid password request"),
            @ApiResponse(responseCode = "401", description = "Unauthorized")
    })
    public ResponseEntity<?> updatePassword(@Valid @RequestBody UpdatePasswordRequest request){
        try {
            Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
            String username = authentication.getName();
            userservice.updatePassword(request,username);
            return new ResponseEntity<>(Map.of("message", "User password successfully updated"), HttpStatus.OK);
        }catch (Exception e){
            return new ResponseEntity<>(Map.of("message",e.getMessage()),HttpStatus.BAD_REQUEST);
        }
    }
    @DeleteMapping
    @Operation(
            summary = "Delete user account",
            description = "Permanently deletes the authenticated user's account."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Account deleted successfully"),
            @ApiResponse(responseCode = "400", description = "Account deletion failed"),
            @ApiResponse(responseCode = "401", description = "Unauthorized")
    })
    public ResponseEntity<?> deleteUser() {
        try {
            Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
            userrepo.deleteByUsername(authentication.getName());
            return new ResponseEntity<>(HttpStatus.OK);
        }catch (Exception e){
            return new ResponseEntity<>(Map.of("message","Error while  deleting your profile"),HttpStatus.BAD_REQUEST);
        }
    }
    @GetMapping("/auth/me")
    public ResponseEntity<?> verifyCurrentUser() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String username = authentication.getName();
        UserEntry user = userrepo.findByUsername(username);
        if(user==null){
            return new ResponseEntity<>(Map.of("message", "User not found"), HttpStatus.NOT_FOUND);
        }
        UserResponse userResponse = new UserResponse();
        userResponse.setUsername(username);
        userResponse.setEmail(user.getEmail());
        userResponse.setFullName(user.getFullName());
        userResponse.setId(user.getId().toString());
        return new ResponseEntity<>(userResponse, HttpStatus.OK);
    }
    @GetMapping("/overview")
    @Operation(
            summary = "Get dashboard overview",
            description = "Retrieves personalized overview data for the authenticated user to populate the EchoInk dashboard."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Overview retrieved successfully"),
            @ApiResponse(responseCode = "400", description = "Failed to retrieve overview"),
            @ApiResponse(responseCode = "401", description = "Unauthorized")
    })
    public ResponseEntity<?> getOverview() {
        try{
            Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
            String username = authentication.getName();
            OverviewResponseDto response=overviewService.getOverview(username);
            return new ResponseEntity<>(response, HttpStatus.OK);
        }catch (Exception e){
            return new ResponseEntity<>(Map.of("message","Error while fetching user details!"),HttpStatus.BAD_REQUEST);
        }
    }
    @GetMapping("/getProfile")
    @Operation(
            summary = "Get user profile",
            description = "Retrieves the profile details of the currently authenticated user."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Profile retrieved successfully"),
            @ApiResponse(responseCode = "400", description = "Failed to retrieve profile"),
            @ApiResponse(responseCode = "401", description = "Unauthorized")
    })
    public ResponseEntity<?> getProfile() {
        try{
            Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
            String username = authentication.getName();
            ProfileResponse response=userservice.getProfile(username);
            return new ResponseEntity<>(response, HttpStatus.OK);
        }catch (Exception e){
            return new ResponseEntity<>(Map.of("message","Error while fetching profile!"),HttpStatus.BAD_REQUEST);
        }
    }
    @GetMapping("/enable/sentimentAnalysis")
    @Operation(
            summary = "Enable Monthly Reflections",
            description = "Enables the user's monthly reflection feature, allowing personalized reflections to be generated and delivered via email."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Monthly Reflections enabled successfully"),
            @ApiResponse(responseCode = "400", description = "User not found or email unavailable"),
            @ApiResponse(responseCode = "401", description = "Unauthorized")
    })
    public ResponseEntity<?> enableSentimentAnalysis() {

            Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
            String username = authentication.getName();
            UserEntry user = userrepo.findByUsername(username);
            if(user==null){
                return new ResponseEntity<>(Map.of("message", "User not found"), HttpStatus.BAD_REQUEST);
            }
            if(user.getEmail().isBlank()){
                return new ResponseEntity<>(Map.of("message", "Email is empty"), HttpStatus.BAD_REQUEST);
            }
            user.setSentimentAnalysis(Boolean.TRUE);
            userrepo.save(user);
            return new ResponseEntity<>(HttpStatus.OK);
    }
    @GetMapping("/disable/sentimentAnalysis")
    @Operation(
            summary = "Disable Monthly Reflections",
            description = "Disables the monthly reflection feature for the authenticated user."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Monthly Reflections disabled successfully"),
            @ApiResponse(responseCode = "400", description = "User not found"),
            @ApiResponse(responseCode = "401", description = "Unauthorized")
    })
    public ResponseEntity<?> disableSentimentAnalysis() {

        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String username = authentication.getName();
        UserEntry user = userrepo.findByUsername(username);
        if(user==null){
            return new ResponseEntity<>(Map.of("message", "User not found"), HttpStatus.BAD_REQUEST);
        }
        user.setSentimentAnalysis(Boolean.FALSE);
        userrepo.save(user);
        return new ResponseEntity<>(HttpStatus.OK);
    }
    @GetMapping("/monthlyReflectionPreference")
    @Operation(
            summary = "Get Monthly Reflection preference",
            description = "Checks whether the authenticated user has enabled or disabled Monthly Reflections."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Preference retrieved successfully"),
            @ApiResponse(responseCode = "400", description = "User not found"),
            @ApiResponse(responseCode = "401", description = "Unauthorized")
    })
    public ResponseEntity<?> monthlyReflectionPreference() {

        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String username = authentication.getName();
        UserEntry user = userrepo.findByUsername(username);
        if(user==null){
            return new ResponseEntity<>(Map.of("message", "User not found"), HttpStatus.BAD_REQUEST);
        }
        if(user.isSentimentAnalysis()){
            return new ResponseEntity<>(Map.of("monthlyReflectionEnabled", true), HttpStatus.OK);
        }
        return new ResponseEntity<>(Map.of("monthlyReflectionEnabled",false), HttpStatus.OK);
    }


}
