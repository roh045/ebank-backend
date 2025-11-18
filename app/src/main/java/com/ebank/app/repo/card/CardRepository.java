package com.ebank.app.repo.card;

import com.ebank.app.model.card.*;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CardRepository extends JpaRepository<Card, Long> {
}
