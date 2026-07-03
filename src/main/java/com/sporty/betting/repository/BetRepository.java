package com.sporty.betting.repository;

import com.sporty.betting.domain.Bet;
import com.sporty.betting.domain.BetStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface BetRepository extends JpaRepository<Bet, Long> {

    List<Bet> findByEventIdAndStatus(Long eventId, BetStatus status);
}