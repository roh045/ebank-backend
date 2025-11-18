package com.ebank.app.controller;

import com.ebank.app.model.card.Card;
import com.ebank.app.model.card.CardTransaction;
import com.ebank.app.repo.card.CardRepository;
import com.ebank.app.repo.card.CardTransactionRepository;
import com.ebank.app.utill.CardUtils;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.*;

@RestController
@RequestMapping("/api/cards")
@CrossOrigin(origins = "*")
public class CardController {

    private final CardRepository cardRepo;
    private final CardTransactionRepository txnRepo;

    public CardController(CardRepository cardRepo, CardTransactionRepository txnRepo) {
        this.cardRepo = cardRepo;
        this.txnRepo = txnRepo;
    }

    // ============================================================
    // CREATE DEBIT CARD
    // ============================================================
    @PostMapping("/debit/create")
    public ResponseEntity<?> createDebit(@RequestBody Map<String, String> body) {

        Card card = new Card();
        card.setAccountNumber(body.get("accountNumber"));
        card.setCardType("DEBIT");

        card.setCardNumber(CardUtils.randomCardNumber());
        card.setCvv(CardUtils.randomCVV());
        card.setExpiry(CardUtils.expiry());
        card.setPinHash(CardUtils.hashPin(body.get("pin")));

        cardRepo.save(card);
        return ResponseEntity.ok(maskCard(card));
    }

    // ============================================================
    // CREATE CREDIT CARD
    // ============================================================
    @PostMapping("/credit/create")
    public ResponseEntity<?> createCredit(@RequestBody Map<String, String> body) {

        Card card = new Card();
        card.setAccountNumber(body.get("accountNumber"));
        card.setCardType("CREDIT");

        card.setCardNumber(CardUtils.randomCardNumber());
        card.setCvv(CardUtils.randomCVV());
        card.setExpiry(CardUtils.expiry());
        card.setPinHash(CardUtils.hashPin(body.get("pin")));

        BigDecimal limit = new BigDecimal(body.get("creditLimit"));
        card.setCreditLimit(limit);
        card.setAvailableLimit(limit);

        cardRepo.save(card);
        return ResponseEntity.ok(maskCard(card));
    }

    // ============================================================
    // BLOCK CARD
    // ============================================================
    @PutMapping("/{id}/block")
    public ResponseEntity<?> blockCard(@PathVariable Long id) {
        Card card = cardRepo.findById(id).orElseThrow();
        card.setBlocked(true);
        cardRepo.save(card);
        return ResponseEntity.ok("Card blocked successfully");
    }

    // ============================================================
    // ACTIVATE CARD
    // ============================================================
    @PutMapping("/{id}/activate")
    public ResponseEntity<?> activateCard(@PathVariable Long id) {
        Card card = cardRepo.findById(id).orElseThrow();
        card.setBlocked(false);
        cardRepo.save(card);
        return ResponseEntity.ok("Card activated successfully");
    }

    // ============================================================
    // CHANGE PIN
    // ============================================================
    @PutMapping("/{id}/pin")
    public ResponseEntity<?> changePin(@PathVariable Long id,
                                       @RequestBody Map<String, String> body) {

        Card card = cardRepo.findById(id).orElseThrow();

        if (!CardUtils.verifyPin(body.get("oldPin"), card.getPinHash()))
            return ResponseEntity.badRequest().body("Incorrect old PIN");

        card.setPinHash(CardUtils.hashPin(body.get("newPin")));
        cardRepo.save(card);

        return ResponseEntity.ok("PIN updated successfully");
    }

    // ============================================================
    // DEBIT TRANSACTION
    // ============================================================
    @PostMapping("/{id}/debit")
    public ResponseEntity<?> performDebit(@PathVariable Long id,
                                          @RequestBody Map<String, Object> body) {

        Card card = cardRepo.findById(id).orElseThrow();

        if (card.isBlocked() || !card.isActive())
            return ResponseEntity.badRequest().body("Card is inactive or blocked");

        if (!CardUtils.verifyPin(body.get("pin").toString(), card.getPinHash()))
            return ResponseEntity.badRequest().body("Incorrect PIN");

        CardTransaction tx = new CardTransaction();
        tx.setCardId(id);
        tx.setAmount(new BigDecimal(body.get("amount").toString()));
        tx.setType("DEBIT");
        tx.setDescription(body.get("description").toString());

        txnRepo.save(tx);

        return ResponseEntity.ok(tx);
    }

    // ============================================================
    // CREDIT PURCHASE
    // ============================================================
    @PostMapping("/{id}/charge")
    public ResponseEntity<?> creditCharge(@PathVariable Long id,
                                          @RequestBody Map<String, Object> body) {

        Card card = cardRepo.findById(id).orElseThrow();

        BigDecimal amount = new BigDecimal(body.get("amount").toString());

        if (amount.compareTo(card.getAvailableLimit()) > 0)
            return ResponseEntity.badRequest().body("Credit limit exceeded");

        card.setAvailableLimit(card.getAvailableLimit().subtract(amount));
        cardRepo.save(card);

        CardTransaction tx = new CardTransaction();
        tx.setCardId(id);
        tx.setAmount(amount);
        tx.setType("CHARGE");
        tx.setDescription(body.get("description").toString());

        txnRepo.save(tx);

        return ResponseEntity.ok(tx);
    }

    // ============================================================
    // PAY CREDIT BILL
    // ============================================================
    @PostMapping("/{id}/pay")
    public ResponseEntity<?> payBill(@PathVariable Long id,
                                     @RequestBody Map<String, Object> body) {

        Card card = cardRepo.findById(id).orElseThrow();
        BigDecimal amount = new BigDecimal(body.get("amount").toString());

        BigDecimal restored = card.getAvailableLimit().add(amount);
        if (restored.compareTo(card.getCreditLimit()) > 0)
            restored = card.getCreditLimit();

        card.setAvailableLimit(restored);
        cardRepo.save(card);

        CardTransaction tx = new CardTransaction();
        tx.setCardId(id);
        tx.setAmount(amount);
        tx.setType("PAYMENT");
        tx.setDescription(body.get("description").toString());

        txnRepo.save(tx);

        return ResponseEntity.ok(tx);
    }

    // ============================================================
    // GET CARD BY ID
    // ============================================================
    @GetMapping("/{id}")
    public ResponseEntity<?> getCard(@PathVariable Long id) {
        Card card = cardRepo.findById(id).orElseThrow();
        return ResponseEntity.ok(maskCard(card));
    }

    // ============================================================
    // GET ALL CARDS BY ACCOUNT NUMBER (IMPORTANT)
    // ============================================================
    @GetMapping("/account/{accountNumber}")
    public List<Map<String, Object>> getCardsByAccount(@PathVariable String accountNumber) {

        List<Card> cards = cardRepo.findAll()
                .stream()
                .filter(c -> accountNumber.equals(c.getAccountNumber()))
                .toList();

        List<Map<String, Object>> maskedCards = new ArrayList<>();
        for (Card c : cards) {
            maskedCards.add(maskCard(c));
        }

        return maskedCards;
    }

    // ============================================================
    // MASK CARD DETAILS
    // ============================================================
    private Map<String, Object> maskCard(Card c) {
        Map<String, Object> m = new HashMap<>();

        m.put("id", c.getId());
        m.put("accountNumber", c.getAccountNumber());
        m.put("cardType", c.getCardType());
        m.put("expiry", c.getExpiry());
        m.put("active", c.isActive());
        m.put("blocked", c.isBlocked());
        m.put("creditLimit", c.getCreditLimit());
        m.put("availableLimit", c.getAvailableLimit());

        String num = c.getCardNumber();
        m.put("cardNumber", "**** **** **** " + num.substring(num.length() - 4));

        return m;
    }
}
