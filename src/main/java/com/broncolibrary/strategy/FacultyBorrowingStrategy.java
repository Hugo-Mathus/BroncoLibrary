package com.broncolibrary.strategy;

import com.broncolibrary.config.LibraryConfiguration;
import java.math.BigDecimal;

public final class FacultyBorrowingStrategy implements BorrowingStrategy {
    @Override public int getBorrowLimit() { return LibraryConfiguration.getInstance().getFacultyBorrowLimit(); }
    @Override public int getLoanDays() { return LibraryConfiguration.getInstance().getFacultyLoanDays(); }
    @Override public BigDecimal getDailyFineRate() { return LibraryConfiguration.getInstance().getFacultyFineRate(); }
}
