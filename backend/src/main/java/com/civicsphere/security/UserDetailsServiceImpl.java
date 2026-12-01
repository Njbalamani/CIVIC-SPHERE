package com.civicsphere.security;

import com.civicsphere.common.exception.ApiException;
import com.civicsphere.domain.User;
import com.civicsphere.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class UserDetailsServiceImpl implements UserDetailsService {
    private final UserRepository userRepository;

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new UsernameNotFoundException("User not found: " + username));
        if (!user.isActive()) {
            throw new ApiException(HttpStatus.FORBIDDEN, "User account is disabled");
        }
        return new UserPrincipal(user.getId(), user.getUsername(), user.getPasswordHash(), user.getRole().name(),
                user.getCitizen() == null ? null : user.getCitizen().getId(),
                user.getDepartment() == null ? null : user.getDepartment().getId(), user.isActive());
    }
}
