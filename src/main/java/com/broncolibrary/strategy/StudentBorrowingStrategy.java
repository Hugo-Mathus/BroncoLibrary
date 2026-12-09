package com.broncolibrary.strategy;

import com.broncolibrary.config.LibraryConfiguration;
import java.math.BigDecimal;

public final class StudentBorrowingStrategy implements BorrowingStrategy {
    @Override public int getBorrowLimit() { return LibraryConfiguration.getInstance().getStudentBorrowLimit(); }
    @Override public int getLoanDays() { return LibraryConfiguration.getInstance().getStudentLoanDays(); }
    @Override public BigDecimal getDailyFineRate() { return LibraryConfiguration.getInstance().getStudentFineRate(); }
}
