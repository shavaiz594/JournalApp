package org.example.Filter;

import org.example.Service.TokenBlackListService;
import org.example.Service.UserserviceAuth;
import org.example.Utils.JwtUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
@Component
public class Jwtfilter extends OncePerRequestFilter {
    @Autowired
    private UserserviceAuth userserviceAuth;
    @Autowired
    private JwtUtil jwtutil;
    @Autowired
    private TokenBlackListService tokenBlacklistService;
    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain chain) throws ServletException, IOException {
        String authorizationHeader = request.getHeader("Authorization");
        String username = null;
        String jwt = null;
        if (authorizationHeader != null &&
                authorizationHeader.startsWith("Bearer ")) {

            jwt = authorizationHeader.substring(7);
            if (Boolean.TRUE.equals(jwtutil.validateToken(jwt))) {
                if (tokenBlacklistService.isRevoked(jwt)) {
                    response.sendError(
                            HttpServletResponse.SC_UNAUTHORIZED,
                            "JWT has been revoked"
                    );
                    return;
                }
                username = jwtutil.extractUsername(jwt);
            }
        }
        if (username != null &&
                SecurityContextHolder.getContext()
                        .getAuthentication() == null) {
            UserDetails userDetails =
                    userserviceAuth.loadUserByUsername(username);
            UsernamePasswordAuthenticationToken auth =
                    new UsernamePasswordAuthenticationToken(
                            userDetails,
                            null,
                            userDetails.getAuthorities()
                    );
            auth.setDetails(
                    new WebAuthenticationDetailsSource()
                            .buildDetails(request)
            );
            SecurityContextHolder.getContext()
                    .setAuthentication(auth);
        }
        chain.doFilter(request, response);
    }
}
