package org.example.controller;

import jakarta.validation.Valid;
import org.example.Dto.UserLogin;
import org.example.Dto.UserSignup;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;
import org.example.Service.MonthlyReflectionService;
import org.example.Service.Userservice;
import org.example.Service.UserserviceAuth;
import org.example.Utils.JwtUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/public")
@Slf4j
@Tag(name="PUBLIC APIs")
public class PublicController {
    @Autowired
    Userservice userservice;
    @Autowired
    private AuthenticationManager authenticationManager;
    @Autowired
    private UserserviceAuth userserviceAuth;
    @Autowired
    private JwtUtil jwtutil;
    @Autowired
    private MonthlyReflectionService monthlyReflectionService;
    @PostMapping("/signup")
    @Operation(summary = "Saves the Info of the new user")
    public ResponseEntity<?> signup(@Valid @RequestBody UserSignup usersignup) {
        try {
            userservice.saveEntry(usersignup);
            return new ResponseEntity<>(Map.of("message","Signup Successfull"),HttpStatus.OK);
        }catch (Exception e){
            return new ResponseEntity<>(Map.of("message","Signup Failed"),HttpStatus.BAD_REQUEST);
        }
    }
    @PostMapping("/login")
    @Operation(summary = "Verifies the user and generates a JWT token")
    public ResponseEntity<?> login(@Valid @RequestBody UserLogin userEntry) {
        try{
            authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(userEntry.getUsername(), userEntry.getPassword()));
            UserDetails userDetails=userserviceAuth.loadUserByUsername(userEntry.getUsername());
            String jwt= jwtutil.generateToken(userDetails.getUsername());
            log.info("Login Successful");
            return new ResponseEntity<>(jwt,HttpStatus.OK);
        }catch(Exception e){
            log.error("Exception occurred while signing up",e);
            return new ResponseEntity<>(Map.of("message","Email or password is incorrect"),HttpStatus.UNAUTHORIZED);
        }
    }
    @GetMapping("/")
    public ResponseEntity<?>healthcheck() {
        return new ResponseEntity<>("Backend Service is currently running",HttpStatus.OK);
    }
    @GetMapping("/Awake")
    public ResponseEntity<?>awake(){
        return new ResponseEntity<>(HttpStatus.OK);
    }
}
