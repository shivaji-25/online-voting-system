package com.securevote.config;

import com.securevote.entity.Poll;
import com.securevote.entity.PollOption;
import com.securevote.entity.Voter;
import com.securevote.entity.Poll.PollStatus;
import com.securevote.repository.PollRepository;
import com.securevote.repository.VoterRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class DataInitializer implements CommandLineRunner {

    private final PollRepository pollRepository;
    private final VoterRepository voterRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    public void run(String... args) {
        // Create default admin user
        if (!voterRepository.existsByVoterId("ADMIN001")) {
            Voter admin = Voter.builder()
                    .voterId("ADMIN001")
                    .passwordHash(passwordEncoder.encode("admin123"))
                    .fullName("System Administrator")
                    .walletAddress("0xADMIN000000000000")
                    .role(Voter.Role.ADMIN)
                    .verified(true)
                    .blockchainIdentityHash("admin-genesis-hash")
                    .build();
            voterRepository.save(admin);
        }

        if (pollRepository.count() > 0) return;

        Poll poll = Poll.builder()
                .title("Network Upgrade: v2.4 protocol implementation")
                .description("Proposal to implement a new sharding mechanism to reduce transaction costs by 40% across all voting jurisdictions.")
                .code("GOV-2024-08")
                .status(PollStatus.ACTIVE)
                .build();
        
        PollOption option1 = PollOption.builder().poll(poll).label("Yes").displayOrder(0).build();
        PollOption option2 = PollOption.builder().poll(poll).label("No").displayOrder(1).build();
        PollOption option3 = PollOption.builder().poll(poll).label("Abstain").displayOrder(2).build();
        poll.getOptions().add(option1);
        poll.getOptions().add(option2);
        poll.getOptions().add(option3);
        pollRepository.save(poll);

        Poll poll2 = Poll.builder()
                .title("Treasury Allocation: Q3 Infrastructure Fund")
                .description("Decide the split between layer-2 scaling and security audits.")
                .code("TREASURY-001")
                .status(PollStatus.ACTIVE)
                .build();
        
        PollOption poll2Option1 = PollOption.builder().poll(poll2).label("70% Scaling / 30% Security").displayOrder(0).build();
        PollOption poll2Option2 = PollOption.builder().poll(poll2).label("50% / 50%").displayOrder(1).build();
        PollOption poll2Option3 = PollOption.builder().poll(poll2).label("30% Scaling / 70% Security").displayOrder(2).build();
        poll2.getOptions().add(poll2Option1);
        poll2.getOptions().add(poll2Option2);
        poll2.getOptions().add(poll2Option3);
        pollRepository.save(poll2);
    }
}
