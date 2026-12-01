package model;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;

// Stores the details of each bank transaction
public record Transaction(

        String type,
        BigDecimal amount,
        BigDecimal balanceAfter,
        String reference,
        LocalDateTime timestamp

) implements Serializable {
}