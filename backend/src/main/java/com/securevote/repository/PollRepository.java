package com.securevote.repository;

import com.securevote.entity.Poll;
import com.securevote.entity.Poll.PollStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface PollRepository extends JpaRepository<Poll, Long> {

    Optional<Poll> findByCode(String code);
    List<Poll> findByStatus(PollStatus status);
}
