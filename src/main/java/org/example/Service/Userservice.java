package org.example.Service;

import org.example.Dto.ProfileResponse;
import org.example.Dto.UpdatePasswordRequest;
import org.example.Dto.UpdateUserEntryRequest;
import org.example.Dto.UserSignup;
import lombok.extern.slf4j.Slf4j;
import org.bson.types.ObjectId;
import org.example.entity.UserEntry;
import org.example.repository.Userrepo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;
@Service
@Slf4j
public class Userservice {
    @Autowired
    private Userrepo userrepo;
    private static final PasswordEncoder passwordEncoder = new BCryptPasswordEncoder();
    public void Saveentry(UserSignup userEntry) {
        try {
            UserEntry userentry = new UserEntry();
            userentry.setUsername(userEntry.getUsername());
            userentry.setEmail(userEntry.getEmail());
            userentry.setPassword(passwordEncoder.encode(userEntry.getPassword()));
            userentry.setRoles(Arrays.asList("USER"));
            userentry.setFullName(userEntry.getFullName());
            userrepo.save(userentry);
        }
        catch (Exception e) {
            log.error("error occured for {} :", userEntry.getUsername(), e);
        }
    }
    public void saveAdmin(UserEntry userEntry) {
        userEntry.setPassword(passwordEncoder.encode(userEntry.getPassword()));
        userEntry.setRoles(Arrays.asList("USER","ADMIN"));
        userrepo.save(userEntry);
    }
    public void updatePassword(UpdatePasswordRequest request,String username) {
        UserEntry user = userrepo.findByUsername(username);
        if(user==null){
            throw new RuntimeException("username not found");
        }
        if(!passwordEncoder.matches(request.getOldPassword(),user.getPassword())) {
            throw new RuntimeException("Enter the correct password");
        }
        user.setPassword(passwordEncoder.encode(request.getNewPassword()));
        userrepo.save(user);
    }
    public void updateEntry(UpdateUserEntryRequest userEntry, String username) {
        UserEntry user=userrepo.findByUsername(username);
        if(user==null) {
            throw new RuntimeException("user not found");
        }
        user.setEmail(userEntry.getEmail());
        user.setUsername(userEntry.getUsername());
        user.setFullName(userEntry.getFullName());
        userrepo.save(user);
    }
    public List<UserEntry> Getall() {
        return userrepo.findAll();
    }
    public Optional<UserEntry> getjournalentry(ObjectId id) {
        return userrepo.findById(id);
    }
    public UserEntry findByUsername(String username){
        return userrepo.findByUsername(username);
    }
    public ProfileResponse getProfile(String username){
        UserEntry user=userrepo.findByUsername(username);
        if(user==null) {
            throw new RuntimeException("user not found");
        }
        ProfileResponse profileResponse = new ProfileResponse();
        profileResponse.setUsername(user.getUsername());
        profileResponse.setEmail(user.getEmail());
        profileResponse.setMemberSince(user.getCreatedAt());
        profileResponse.setName(user.getFullName());
        return profileResponse;
    }
}
