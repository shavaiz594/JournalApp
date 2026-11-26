package org.example.controller;

import org.example.Dto.*;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.example.Api.response.WeatherResponse;
import org.example.Service.OverviewService;
import org.example.Service.Userservice;
import org.example.Service.Weatherservice;
import org.example.Utils.JWTUtil;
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
@Tag(name="USER APIs")
public class UserController {
    @Autowired
    private Userservice userservice;
    @Autowired
    private Userrepo userrepo;
    @Autowired
    private Weatherservice weatherservice;
    @Autowired
    private OverviewService overviewService;
    @Autowired
    private JWTUtil jwtutil;
    @PostMapping("/update/profile")
    @Operation(summary = "Updates the user info like password and username")
    public ResponseEntity<?> updateUser(@RequestBody UpdateUserEntryRequest userEntry) {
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
    public ResponseEntity<?> updatePassword(@RequestBody UpdatePasswordRequest request){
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
    @Operation(summary = "Deletes the User info based on correct credentials")
    public ResponseEntity<?> deleteUser(@RequestBody UserEntry userentry) {
        try {
            Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
            userrepo.deleteByUsername(authentication.getName());
            return new ResponseEntity<>(HttpStatus.OK);
        }catch (Exception e){
            return new ResponseEntity<>(Map.of("message","Error while  deleting your profile"),HttpStatus.BAD_REQUEST);
        }
    }
    @GetMapping
    @Operation(summary = "Greets the user with username and also mentions todays weather")
    public ResponseEntity<?> Greeting() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        WeatherResponse weatherresponse = weatherservice.getWeather("Hyderabad");
        String greeting="";
        if(weatherresponse!=null){
            greeting=", The weather feels like "+weatherresponse.getMain().getFeels_like();
        }
        return new ResponseEntity<>("Hi "+ authentication.getName()+ greeting, HttpStatus.OK);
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
    public ResponseEntity<?> MonthlyReflectionPreference() {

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
