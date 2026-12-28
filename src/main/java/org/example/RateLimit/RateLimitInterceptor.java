package org.example.RateLimit;

import io.github.bucket4j.ConsumptionProbe;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.util.AntPathMatcher;
import org.springframework.web.servlet.HandlerInterceptor;

import java.time.Duration;
import java.util.List;

@Component
public class RateLimitInterceptor implements HandlerInterceptor {
    @Autowired
    private RateLimitService rateLimitService;
    @Autowired
    private List<RateLimitRule> rules;
    private final AntPathMatcher pathMatcher = new AntPathMatcher();
    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
        String path=request.getRequestURI()
                .substring(request.getContextPath().length());
        HttpMethod method;
        try{
            method=HttpMethod.valueOf(request.getMethod());
        }catch (Exception e){
            return true;
        }
        RateLimitRule rule=rules.stream()
                .filter(r->r.method()==method)
                .filter(r->pathMatcher.match(r.path(),path))
                .findFirst()
                .orElse(null);
        if(rule==null){
            rule =new RateLimitRule(
                    "DEFAULT_"+method+"_"+path,
                    path,
                    method,
                    100,
                    Duration.ofMinutes(1)
            );
        }
        String identity;
        if(rule.id().equals("LOGIN_POST")||rule.id().equals("SIGNUP_POST")){
            identity="IP:"+request.getRemoteAddr();
        }else{
            Authentication authentication= SecurityContextHolder.getContext().getAuthentication();
            if(authentication!=null && authentication.isAuthenticated() &&
                    !(authentication instanceof AnonymousAuthenticationToken)){
                identity="USER:"+authentication.getName();
            }else{
                identity="IP:"+request.getRemoteAddr();
            }
        }
        String key=rule.id()+":"+identity;
        ConsumptionProbe probe=rateLimitService.consume(
                key,
                rule.limit(),
                rule.duration()
        );
        response.setHeader(
                "X-Rate-Limit-Limit",
                String.valueOf(rule.limit())
        );

        if (probe.isConsumed()) {

            response.setHeader(
                    "X-Rate-Limit-Remaining",
                    String.valueOf(probe.getRemainingTokens())
            );

            return true;
        }
        long retryAfter = Math.max(
                1,
                (probe.getNanosToWaitForRefill()
                        + 999_999_999L) / 1_000_000_000L
        );
        response.setStatus(
                HttpStatus.TOO_MANY_REQUESTS.value()
        );
        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");
        response.setHeader(
                "Retry-After",
                String.valueOf(retryAfter)
        );
        response.setHeader(
                "X-Rate-Limit-Remaining",
                "0"
        );
        response.getWriter().write(
                "{\"status\":429,"
                        + "\"error\":\"TOO_MANY_REQUESTS\","
                        + "\"message\":\"Too many requests. Please try again later.\"}"
        );

        return false;
    }

}
