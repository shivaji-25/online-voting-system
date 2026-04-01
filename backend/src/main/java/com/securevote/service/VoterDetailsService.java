package com.securevote.service;

import com.securevote.entity.Voter;
import com.securevote.repository.VoterRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import java.util.Collections;

@Service
@RequiredArgsConstructor
public class VoterDetailsService implements UserDetailsService {

    private final VoterRepository voterRepository;

    @Override
    public UserDetails loadUserByUsername(String voterId) throws UsernameNotFoundException {
        Voter voter = voterRepository.findByVoterId(voterId)
                .orElseThrow(() -> new UsernameNotFoundException("Voter not found: " + voterId));
        
        String authority = "ROLE_" + voter.getRole().name();
        
        return new User(
                voter.getVoterId(),
                voter.getPasswordHash(),
                Collections.singletonList(new SimpleGrantedAuthority(authority))
        );
    }
}
