package com.securevote.repository;

import com.securevote.entity.Vote;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;
import java.util.Optional;

public interface VoteRepository extends JpaRepository<Vote, Long> {

    boolean existsByVoterIdAndPollId(Long voterId, Long pollId);
    Optional<Vote> findByVoterIdAndPollId(Long voterId, Long pollId);
    List<Vote> findByPollId(Long pollId);

    @Query("SELECT v.option.id, COUNT(v) FROM Vote v WHERE v.poll.id = :pollId GROUP BY v.option.id")
    List<Object[]> countVotesByOption(Long pollId);
}
