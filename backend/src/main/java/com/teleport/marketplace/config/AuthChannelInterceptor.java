package com.teleport.marketplace.config;

import org.springframework.lang.NonNull;

import com.teleport.marketplace.security.ResourceAccessEvaluator;
import com.teleport.marketplace.security.JwtTokenProvider;
import com.teleport.marketplace.security.UserDetailsServiceImpl;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.messaging.Message;
import org.springframework.messaging.MessageChannel;
import org.springframework.messaging.simp.stomp.StompCommand;
import org.springframework.messaging.simp.stomp.StompHeaderAccessor;
import org.springframework.messaging.support.ChannelInterceptor;
import org.springframework.messaging.support.MessageHeaderAccessor;
import org.springframework.security.core.Authentication;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
@Slf4j
public class AuthChannelInterceptor implements ChannelInterceptor {

    private final JwtTokenProvider tokenProvider;
    private final UserDetailsServiceImpl userDetailsService;
    private final ResourceAccessEvaluator resourceAccessEvaluator;

    @Override
    public Message<?> preSend(@NonNull Message<?> message, @NonNull MessageChannel channel) {
        StompHeaderAccessor accessor = MessageHeaderAccessor.getAccessor(message, StompHeaderAccessor.class);

        if (accessor != null && StompCommand.CONNECT.equals(accessor.getCommand())) {
            // Authenticate flow
            String token = accessor.getFirstNativeHeader("Authorization");
            if (token != null && token.startsWith("Bearer ")) {
                token = token.substring(7);
                if (tokenProvider.validateToken(token)) {
                    String email = tokenProvider.getEmailFromToken(token);
                    UserDetails userDetails = userDetailsService.loadUserByUsername(email);
                    UsernamePasswordAuthenticationToken auth = new UsernamePasswordAuthenticationToken(userDetails,
                            null, userDetails.getAuthorities());
                    accessor.setUser(auth);
                }
            }
        } else if (accessor != null && StompCommand.SUBSCRIBE.equals(accessor.getCommand())) {
            // Authorization flow
            String destination = accessor.getDestination();
            var user = accessor.getUser();

            if (user == null || destination == null) {
                throw new IllegalArgumentException("Unauthenticated subscription attempt");
            }

            // Authorization logic
            if (destination.startsWith("/topic/rfq/")) {
                Long rfqId = Long.parseLong(destination.split("/")[3]);
                if (user instanceof Authentication authentication) {
                    if (!resourceAccessEvaluator.canAccessRFQ(authentication, rfqId)) {
                        log.warn("Unauthorized WebSocket subscription to RFQ {} by user {}", rfqId, user.getName());
                        throw new SecurityException("Unauthorized access to RFQ updates");
                    }
                } else {
                    throw new SecurityException("Unauthenticated access attempt to RFQ updates");
                }
            }
            // Add other patterns like /topic/chat/{roomId} if relevant
        }

        return message;
    }
}
