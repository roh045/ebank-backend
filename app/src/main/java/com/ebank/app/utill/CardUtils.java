package com.ebank.app.utill;

import org.springframework.security.crypto.bcrypt.BCrypt;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Random;

public class CardUtils {

    private static final Random RAND = new Random();

    public static String randomCardNumber() {
        StringBuilder sb = new StringBuilder();
        for(int i = 0; i < 16; i++) sb.append(RAND.nextInt(10));
        return sb.toString();
    }

    public static String randomCVV() {
        return String.format("%03d", RAND.nextInt(1000));
    }

    public static String expiry() {
        return LocalDate.now().plusYears(5)
                .format(DateTimeFormatter.ofPattern("yyyy-MM"));
    }

    public static String hashPin(String pin) {
        return BCrypt.hashpw(pin, BCrypt.gensalt());
    }

    public static boolean verifyPin(String pin, String hash) {
        return BCrypt.checkpw(pin, hash);
    }
}
