package com.broncolibrary.strategy;

import java.math.BigDecimal;

public interface BorrowingStrategy {
    int getBorrowLimit();
    int getLoanDays();
    BigDecimal getDailyFineRate();
}
