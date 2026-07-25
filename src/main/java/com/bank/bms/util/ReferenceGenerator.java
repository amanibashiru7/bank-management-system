package com.bank.bms.util;

import java.security.SecureRandom;
import java.time.format.DateTimeFormatter;
import java.time.LocalDateTime;

/** Utility for generating unique reference and account numbers. */
public final class ReferenceGenerator {

    private static final SecureRandom RANDOM = new SecureRandom();
    private static final DateTimeFormatter FMT = DateTimeFormatter.ofPattern("yyyyMMddHHmmss");

    private ReferenceGenerator() {
    }

    /** Generates a transaction reference like TXN-20250101120000-4821. */
    public static String transactionReference() {
        return "TXN-" + LocalDateTime.now().format(FMT) + "-" + (1000 + RANDOM.nextInt(9000));
    }

    /** Generates a 12-digit account number. */
    public static String accountNumber() {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < 12; i++) {
            sb.append(RANDOM.nextInt(10));
        }
        return sb.toString();
    }
}
