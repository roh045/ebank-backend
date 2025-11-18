package com.ebank.app.repo.card;

import com.ebank.app.model.card.CardTransaction;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface CardTransactionRepository extends JpaRepository<CardTransaction, Long> {
    List<CardTransaction> findByCardIdOrderByCreatedAtDesc(Long cardId);
}
