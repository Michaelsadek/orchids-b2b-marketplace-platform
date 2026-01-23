package com.teleport.marketplace.security;

import com.teleport.marketplace.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@org.springframework.context.annotation.Primary
@RequiredArgsConstructor
public class CustomUserDetailsService implements UserDetailsService {

    private final UserRepository userRepository;
    private final EncryptionService encryptionService;

    @Override
    @Transactional(readOnly = true)
    public UserDetails loadUserByUsername(String email) throws UsernameNotFoundException {
        // Blind Index Lookup
        String emailHash = encryptionService.hash(email);
        com.teleport.marketplace.entity.User user = userRepository.findByEmailHash(emailHash)
                .orElseThrow(() -> new UsernameNotFoundException("User not found: " + emailHash)); // Don't log plain
                                                                                                   // email if possible,
                                                                                                   // or do so
                                                                                                   // carefully.

        return UserDetailsImpl.build(user);
    }
}
