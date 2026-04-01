package com.securevote.service;

import com.securevote.entity.Voter;
import com.securevote.repository.VoterRepository;
import com.securevote.dto.RegisterRequest;
import com.securevote.dto.LoginResponse;
import com.securevote.security.JwtTokenProvider;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final VoterRepository voterRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtTokenProvider tokenProvider;
    private final AuthenticationManager authenticationManager;
    private final BlockchainService blockchainService;

    @Transactional
    public LoginResponse register(RegisterRequest req) {
        if (voterRepository.existsByVoterId(req.getVoterId())) {
            throw new IllegalArgumentException("Voter Number already registered");
        }

        String identityHash = BlockchainService.sha256(req.getVoterId() + ":" + System.currentTimeMillis());
        Voter voter = Voter.builder()
                .voterId(req.getVoterId())
                .passwordHash(passwordEncoder.encode(req.getPassword()))
                .fullName(req.getFullName())
                .walletAddress(req.getWalletAddress())
                .blockchainIdentityHash(identityHash)
                .verified(true)
                .build();

        voter = voterRepository.save(voter);

        String token = tokenProvider.generateToken(voter.getVoterId());
        return LoginResponse.builder()
                .token(token)
                .voterId(voter.getVoterId())
                .fullName(voter.getFullName())
                .walletAddress(voter.getWalletAddress())
                .blockchainIdentityHash(identityHash)
                .build();
    }

    public LoginResponse login(String voterId, String password) {
        Authentication auth = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(voterId, password));
        String token = tokenProvider.generateToken(auth);
        Voter voter = voterRepository.findByVoterId(voterId).orElseThrow();
        return LoginResponse.builder()
                .token(token)
                .voterId(voter.getVoterId())
                .fullName(voter.getFullName())
                .walletAddress(voter.getWalletAddress())
                .blockchainIdentityHash(voter.getBlockchainIdentityHash())
                .build();
    }
}
