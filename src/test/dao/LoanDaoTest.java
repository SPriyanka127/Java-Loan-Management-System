package dao;

import static org.junit.jupiter.api.Assertions.*;
import java.nio.file.Files;
import java.nio.file.Path;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import model.Loan;

class LoanDaoTest {

	private Path testDatabase;
    private LoanDao loanDao;
    private UserDao userDao;
    
    // Creates a separate temporary database before each test
    @BeforeEach
    void setUp() throws Exception {
        testDatabase = Files.createTempFile("a2-loan-test-", ".db");
        
        // Configure the application to use the temporary test database
        System.setProperty(
                "app.db.url",
                "jdbc:sqlite:" + testDatabase.toAbsolutePath());
        userDao = new UserDaoImpl();
        userDao.setup();
        loanDao = new LoanDaoImpl();
        loanDao.setup();
        userDao.createUser(
                "testuser",
                "Test123!",
                "Test",
                "User");
    }
    
    // Removes the temporary database configuration and file after each test.
    @AfterEach
    void tearDown() throws Exception {
        System.clearProperty("app.db.url");
        Files.deleteIfExists(testDatabase);
    }
    
    @Test
    void testValidLoanCreation() throws Exception {
        Loan loan = new Loan(
                0,
                "testuser",
                "ITEM001",
                "Hammer",
                "Test User",
                "Tools",
                java.time.LocalDate.of(2026, 10, 1),
                java.time.LocalDate.of(2026, 10, 10),
                null,
                "Test loan");

        int loanId = loanDao.createLoan(loan);
        assertTrue(loanId > 0);
        var loans = loanDao.getLoans("testuser");
        assertEquals(1, loans.size());
        assertEquals(loanId, loans.get(0).getLoanId());
        assertEquals("ITEM001", loans.get(0).getItemCode());
        assertEquals("Hammer", loans.get(0).getItemName());
    }
    
    @Test
    void testGetLoansForCorrectUser() throws Exception {
        Loan loan1 = new Loan(
                0,
                "testuser",
                "ITEM001",
                "Hammer",
                "Test User",
                "Tools",
                java.time.LocalDate.of(2026, 10, 1),
                java.time.LocalDate.of(2026, 10, 10),
                null,
                null);
        Loan loan2 = new Loan(
                0,
                "testuser",
                "ITEM002",
                "Drill",
                "Test User",
                "Tools",
                java.time.LocalDate.of(2026, 10, 2),
                java.time.LocalDate.of(2026, 10, 12),
                null,
                null);
        loanDao.createLoan(loan1);
        loanDao.createLoan(loan2);
        var loans = loanDao.getLoans("testuser");
        assertEquals(2, loans.size());
        assertEquals("ITEM002", loans.get(0).getItemCode());
        assertEquals("ITEM001", loans.get(1).getItemCode());
    }
    
    @Test
    void testUserCannotAccessAnotherUsersLoans() throws Exception {
        userDao.createUser(
                "otheruser",
                "Other123!",
                "Other",
                "User");
        Loan loan = new Loan(
                0,
                "otheruser",
                "ITEM002",
                "Drill",
                "Other User",
                "Tools",
                java.time.LocalDate.of(2026, 10, 1),
                java.time.LocalDate.of(2026, 10, 10),
                null,
                null);
        loanDao.createLoan(loan);
        var loans = loanDao.getLoans("testuser");
        assertTrue(loans.isEmpty());
    }
    
    @Test
    void testDuplicateActiveItemCodeIsDetected() throws Exception {
        Loan loan = new Loan(
                0,
                "testuser",
                "ITEM001",
                "Hammer",
                "Test User",
                "Tools",
                java.time.LocalDate.of(2026, 10, 1),
                java.time.LocalDate.of(2026, 10, 10),
                null,
                null);
        int loanId = loanDao.createLoan(loan);
        boolean duplicate = loanDao.hasActiveLoanWithItemCode(
                "testuser",
                " item001 ",
                0);
        assertTrue(duplicate);
        assertFalse(
                loanDao.hasActiveLoanWithItemCode(
                        "testuser",
                        "ITEM001",
                        loanId));
    }
    
    @Test
    void testSameItemCodeAllowedForDifferentUser() throws Exception {
        userDao.createUser(
                "otheruser",
                "Other123!",
                "Other",
                "User");
        Loan loan = new Loan(
                0,
                "testuser",
                "ITEM001",
                "Hammer",
                "Test User",
                "Tools",
                java.time.LocalDate.of(2026, 10, 1),
                java.time.LocalDate.of(2026, 10, 10),
                null,
                null);
        loanDao.createLoan(loan);
        boolean duplicate = loanDao.hasActiveLoanWithItemCode(
                "otheruser",
                "ITEM001",
                0);
        assertFalse(duplicate);
    }
    
    @Test
    void testReturnedItemCanBeLoanedAgain() throws Exception {
        Loan firstLoan = new Loan(
                0,
                "testuser",
                "ITEM001",
                "Hammer",
                "Test User",
                "Tools",
                java.time.LocalDate.of(2026, 10, 1),
                java.time.LocalDate.of(2026, 10, 10),
                null,
                null);
        int firstLoanId = loanDao.createLoan(firstLoan);
        loanDao.returnLoan(firstLoanId, "testuser");
        boolean duplicate = loanDao.hasActiveLoanWithItemCode(
                "testuser",
                "ITEM001",
                0);
        assertFalse(duplicate);
        Loan secondLoan = new Loan(
                0,
                "testuser",
                "ITEM001",
                "Hammer",
                "Test User",
                "Tools",
                java.time.LocalDate.of(2026, 10, 11),
                java.time.LocalDate.of(2026, 10, 20),
                null,
                null);
        int secondLoanId = loanDao.createLoan(secondLoan);
        assertTrue(secondLoanId > 0);
        assertNotEquals(firstLoanId, secondLoanId);
    }
    
    @Test
    void testReturnLoanSetsReturnDate() throws Exception {
        Loan loan = new Loan(
                0,
                "testuser",
                "ITEM001",
                "Hammer",
                "Test User",
                "Tools",
                java.time.LocalDate.of(2026, 10, 1),
                java.time.LocalDate.of(2026, 10, 10),
                null,
                null);
        int loanId = loanDao.createLoan(loan);
        loanDao.returnLoan(loanId, "testuser");
        var loans = loanDao.getLoans("testuser");
        assertEquals(1, loans.size());
        assertNotNull(loans.get(0).getReturnDate());
        assertEquals(
                java.time.LocalDate.now(),
                loans.get(0).getReturnDate());
    }
    
    @Test
    void testUserCannotReturnAnotherUsersLoan() throws Exception {
        userDao.createUser(
                "otheruser",
                "Other123!",
                "Other",
                "User");
        Loan loan = new Loan(
                0,
                "otheruser",
                "ITEM002",
                "Drill",
                "Other User",
                "Tools",
                java.time.LocalDate.of(2026, 10, 1),
                java.time.LocalDate.of(2026, 10, 10),
                null,
                null);
        int loanId = loanDao.createLoan(loan);
        loanDao.returnLoan(loanId, "testuser");
        var loans = loanDao.getLoans("otheruser");
        assertEquals(1, loans.size());
        assertNull(loans.get(0).getReturnDate());
    }
}

