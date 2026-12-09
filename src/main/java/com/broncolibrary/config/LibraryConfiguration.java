package com.broncolibrary.config;

import java.math.BigDecimal;

public final class LibraryConfiguration {
    private static final LibraryConfiguration INSTANCE = new LibraryConfiguration();
    private final int studentBorrowLimit = 5, facultyBorrowLimit = 10;
    private final int studentLoanDays = 14, facultyLoanDays = 30;
    private final BigDecimal studentFineRate = new BigDecimal("0.50");
    private final BigDecimal facultyFineRate = new BigDecimal("0.25");
    private LibraryConfiguration() {}
    public static LibraryConfiguration getInstance() { return INSTANCE; }
    public int getStudentBorrowLimit() { return studentBorrowLimit; }
    public int getFacultyBorrowLimit() { return facultyBorrowLimit; }
    public int getStudentLoanDays() { return studentLoanDays; }
    public int getFacultyLoanDays() { return facultyLoanDays; }
    public BigDecimal getStudentFineRate() { return studentFineRate; }
    public BigDecimal getFacultyFineRate() { return facultyFineRate; }
}
