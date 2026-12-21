package dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import model.Loan;

public class LoanDaoImpl implements LoanDao {

    private final String TABLE_NAME = "loans";

    @Override
    public void setup() throws SQLException {
    	// Create the loans table and link each loan to its owner.
        try (Connection connection = Database.getConnection();
             Statement stmt = connection.createStatement()) {

            String sql = "CREATE TABLE IF NOT EXISTS " + TABLE_NAME + " ("
                    + "loan_id INTEGER PRIMARY KEY AUTOINCREMENT,"
                    + "owner_username VARCHAR(20) NOT NULL,"
                    + "item_code VARCHAR(20) NOT NULL,"
                    + "item_name VARCHAR(80) NOT NULL,"
                    + "borrower_name VARCHAR(60) NOT NULL,"
                    + "category VARCHAR(20) NOT NULL,"
                    + "loan_date TEXT NOT NULL,"
                    + "due_date TEXT NOT NULL,"
                    + "return_date TEXT,"
                    + "note VARCHAR(250),"
                    + "FOREIGN KEY (owner_username) REFERENCES users(username))";

            stmt.executeUpdate(sql);
        }
    }

    @Override
    public int createLoan(Loan loan) throws SQLException {
        String sql = "INSERT INTO " + TABLE_NAME
                + " (owner_username, item_code, item_name, borrower_name, category, "
                + "loan_date, due_date, return_date, note) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)";

        try (Connection connection = Database.getConnection();
             PreparedStatement stmt = connection.prepareStatement(
                     sql, Statement.RETURN_GENERATED_KEYS)) {

            stmt.setString(1, loan.getOwnerUsername());
            stmt.setString(2, loan.getItemCode());
            stmt.setString(3, loan.getItemName());
            stmt.setString(4, loan.getBorrowerName());
            stmt.setString(5, loan.getCategory());
            stmt.setString(6, loan.getLoanDate().toString());
            stmt.setString(7, loan.getDueDate().toString());
            if (loan.getReturnDate() == null) {
                stmt.setNull(8, java.sql.Types.VARCHAR);
            } else {
                stmt.setString(8, loan.getReturnDate().toString());
            }
            stmt.setString(9, loan.getNote());
            stmt.executeUpdate();
            try (ResultSet rs = stmt.getGeneratedKeys()) {
                if (rs.next()) {
                    return rs.getInt(1);
                }
            }
        }
        throw new SQLException("Could not generate loan ID");
    }

    @Override
    public List<Loan> getLoans(String ownerUsername) throws SQLException {
        List<Loan> loans = new ArrayList<>();
        String sql = "SELECT * FROM " + TABLE_NAME
                + " WHERE owner_username = ?"+ "ORDER BY loan_date DESC, loan_id DESC";
        try (Connection connection = Database.getConnection();
             PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setString(1, ownerUsername);
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    loans.add(readLoan(rs));
                }
            }
        }
        return loans;
    }

    @Override
    public void updateLoan(Loan loan) throws SQLException {
        String sql = "UPDATE " + TABLE_NAME
                + " SET item_code = ?, item_name = ?, borrower_name = ?, "
                + "category = ?, due_date = ?, note = ? "
                + "WHERE loan_id = ? AND owner_username = ? AND return_date IS NULL";

        try (Connection connection = Database.getConnection();
             PreparedStatement stmt = connection.prepareStatement(sql)) {

            stmt.setString(1, loan.getItemCode());
            stmt.setString(2, loan.getItemName());
            stmt.setString(3, loan.getBorrowerName());
            stmt.setString(4, loan.getCategory());
            stmt.setString(5, loan.getDueDate().toString());
            stmt.setString(6, loan.getNote());
            stmt.setInt(7, loan.getLoanId());
            stmt.setString(8, loan.getOwnerUsername());
            stmt.executeUpdate();
        }
    }
    
    @Override
    public boolean hasActiveLoanWithItemCode(
            String ownerUsername,
            String itemCode,
            int excludedLoanId) throws SQLException {

        String sql = "SELECT 1 FROM " + TABLE_NAME
                + " WHERE owner_username = ? "
                + "AND UPPER(TRIM(item_code)) = UPPER(TRIM(?)) "
                + "AND return_date IS NULL "
                + "AND loan_id <> ?";

        try (Connection connection = Database.getConnection();
             PreparedStatement stmt = connection.prepareStatement(sql)) {

            stmt.setString(1, ownerUsername);
            stmt.setString(2, itemCode);
            stmt.setInt(3, excludedLoanId);
            try (ResultSet rs = stmt.executeQuery()) {
                return rs.next();
            }
        }
    }

    @Override
    public void returnLoan(int loanId, String ownerUsername) throws SQLException {
        String sql = "UPDATE " + TABLE_NAME
                + " SET return_date = ? "
                + "WHERE loan_id = ? AND owner_username = ? AND return_date IS NULL";

        try (Connection connection = Database.getConnection();
             PreparedStatement stmt = connection.prepareStatement(sql)) {

            stmt.setString(1, LocalDate.now().toString());
            stmt.setInt(2, loanId);
            stmt.setString(3, ownerUsername);
            stmt.executeUpdate();
        }
    }

    @Override
    public void deleteLoan(int loanId, String ownerUsername) throws SQLException {
        String sql = "DELETE FROM " + TABLE_NAME
                + " WHERE loan_id = ? AND owner_username = ?";

        try (Connection connection = Database.getConnection();
             PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setInt(1, loanId);
            stmt.setString(2, ownerUsername);
            stmt.executeUpdate();
        }
    }

    private Loan readLoan(ResultSet rs) throws SQLException {
        String returnDateText = rs.getString("return_date");

        return new Loan(
                rs.getInt("loan_id"),
                rs.getString("owner_username"),
                rs.getString("item_code"),
                rs.getString("item_name"),
                rs.getString("borrower_name"),
                rs.getString("category"),
                LocalDate.parse(rs.getString("loan_date")),
                LocalDate.parse(rs.getString("due_date")),
                returnDateText == null ? null : LocalDate.parse(returnDateText),
                rs.getString("note")
        );
    }
}