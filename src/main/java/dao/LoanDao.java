package dao;

import java.sql.SQLException;
import java.util.List;
import model.Loan;

public interface LoanDao {

    void setup() throws SQLException;

    int createLoan(Loan loan) throws SQLException;

    List<Loan> getLoans(String ownerUsername) throws SQLException;

    void updateLoan(Loan loan) throws SQLException;
    
    boolean hasActiveLoanWithItemCode(String ownerUsername,String itemCode,int excludedLoanId) throws SQLException;

    void returnLoan(int loanId, String ownerUsername) throws SQLException;

    void deleteLoan(int loanId, String ownerUsername) throws SQLException;
}