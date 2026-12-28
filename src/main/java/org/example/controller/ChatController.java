package org.example.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.example.Service.ChatService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.http.codec.ServerSentEvent;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Flux;

@RestController
@RequestMapping("/chat")
@Tag(name = "Keeper of Echoes", description = "AI companion endpoints for conversational assistance and reflection"
)
@SecurityRequirement(name = "Bearer Authentication")
public class ChatController {

    @Autowired
    private ChatService chatService;

    @GetMapping(
            value = "/echoink",
            produces = MediaType.TEXT_EVENT_STREAM_VALUE
    )
    @Operation(
            summary = "Chat with Keeper of Echoes",
            description = "Streams AI-generated responses from Keeper of Echoes based on the user's message and relevant journal memories using Server-Sent Events (SSE)."
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "AI response streamed successfully"),
            @ApiResponse(responseCode = "400", description = "Invalid message request"),
            @ApiResponse(responseCode = "401", description = "Unauthorized - JWT token missing or invalid")
    })
    public Flux<ServerSentEvent<String>> askEchoInk(
            @RequestParam String message) {

        Authentication authentication =
                SecurityContextHolder.getContext().getAuthentication();

        String username = authentication.getName();

        return chatService.askEchoInk(message, username)
                .map(chunk ->
                        ServerSentEvent.builder(chunk).build()
                );
    }
}

