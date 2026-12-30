package org.example.Service;

import org.example.Exception.AiQuotaExceededException;
import org.example.entity.UserEntry;
import org.example.repository.Userrepo;
import org.springframework.ai.chat.metadata.Usage;
import org.springframework.ai.chat.model.ChatResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;

import java.time.LocalDate;
import java.time.ZoneId;
import java.util.Objects;
import java.util.concurrent.atomic.AtomicLong;

@Service
public class KeeperTokenUsageService {

    @Autowired
    private Userrepo userrepo;
    private static final long DAILY_LIMIT=12000;
    private static final ZoneId ZONE = ZoneId.of("Asia/Kolkata");
    public void checkDailyLimit(UserEntry user){
        LocalDate now = LocalDate.now(ZONE);
        if(user.getTokenUsageDate()==null || !user.getTokenUsageDate().equals(now)){
            user.setTokensRemaining(DAILY_LIMIT);
            user.setTokenUsageDate(now);
            userrepo.save(user);
        }
        if (user.getTokensRemaining() <= 1000) {
            throw new AiQuotaExceededException("Your daily Keeper token limit has been reached.");
        }
    }
    public void updateTokenUsage(UserEntry user,long totalTokens){
        if(totalTokens<=0){
            return;
        }
        user.setTotalTokensConsumed(user.getTotalTokensConsumed()+totalTokens);
        user.setTokensRemaining(user.getTokensRemaining()-totalTokens);
        userrepo.save(user);
    }
    public Flux<String> trackTokenUsage(Flux<ChatResponse> responseFlux,UserEntry user){
        AtomicLong totalTokens=new AtomicLong(0);
        return responseFlux
                .doOnNext(response->{
                    Usage usage=response.getMetadata().getUsage();
                    totalTokens.set(usage.getTotalTokens().longValue());
                })
                .map(response->
                        response.getResult()
                                .getOutput()
                                .getText()
                        )
                .filter(Objects::nonNull)
                .concatWith(Flux.defer(()->{
                    long tokens=totalTokens.get();
                    if(tokens>0){
                        updateTokenUsage(user,tokens);
                    }
                    return Flux.empty();
                }));
    }
}
