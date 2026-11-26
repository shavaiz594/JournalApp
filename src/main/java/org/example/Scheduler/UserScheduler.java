package org.example.Scheduler;

import org.example.Cache.AppCache;
import org.example.Service.EmailService;
import org.example.repository.UserRepoImpl;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
public class UserScheduler {
    @Autowired
    private EmailService emailService;
    @Autowired
    private UserRepoImpl userRepoImpl;
    @Autowired
    private AppCache appCache;
    @Scheduled(cron = "0 0/10 * ? * *")
    public void clearAppCache() {
        appCache.init();
    }
}
