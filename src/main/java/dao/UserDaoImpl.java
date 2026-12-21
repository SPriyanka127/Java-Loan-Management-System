package dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.security.GeneralSecurityException;
import model.User;

public class UserDaoImpl implements UserDao {
	private final String TABLE_NAME = "users";

	public UserDaoImpl() {
	}

	@Override
	public void setup() throws SQLException {
		// Create the users table if it does not already exist.
		try (Connection connection = Database.getConnection();
				Statement stmt = connection.createStatement();) {
			String sql = "CREATE TABLE IF NOT EXISTS " + TABLE_NAME + " (username VARCHAR(10) NOT NULL,"
					+ "password_hash TEXT NOT NULL,"
			        + "password_salt TEXT NOT NULL,"
			        + "password_iterations INTEGER NOT NULL,"
			        + "password_key_length INTEGER NOT NULL," + "first_name VARCHAR(50) NOT NULL,"
			        + "last_name VARCHAR(50) NOT NULL,"+ "PRIMARY KEY (username))";
			stmt.executeUpdate(sql);
		} 
	}

	@Override
	public User getUser(String username, String password) throws SQLException {
	    String sql = "SELECT * FROM " + TABLE_NAME
	            + " WHERE LOWER(username) = LOWER(?)";
	    try (Connection connection = Database.getConnection();
	         PreparedStatement stmt = connection.prepareStatement(sql)) {
	        stmt.setString(1, username);
	        try (ResultSet rs = stmt.executeQuery()) {
	            if (rs.next()) {
	                String storedHash = rs.getString("password_hash");
	                String storedSalt = rs.getString("password_salt");
	                int iterations = rs.getInt("password_iterations");
	                int keyLength = rs.getInt("password_key_length");
	                try {
	                    boolean valid = PasswordUtil.verifyPassword(
	                            password,
	                            storedHash,
	                            storedSalt,
	                            iterations,
	                            keyLength);
	                    if (!valid) {
	                        return null;
	                    }
	                } catch (GeneralSecurityException e) {
	                    throw new SQLException("Could not verify password", e);
	                }
	                User user = new User();
	                user.setUsername(rs.getString("username"));
	                user.setFirstName(rs.getString("first_name"));
	                user.setLastName(rs.getString("last_name"));
	                return user;
	            }
	            return null;
	        }
	    }
	}

	@Override
	public User createUser(String username, String password, String firstName, String lastName) throws SQLException {
		String checkSql = "SELECT username FROM " + TABLE_NAME + " WHERE LOWER(username) = LOWER(?)";
		try (Connection connection = Database.getConnection();
		     PreparedStatement checkStmt = connection.prepareStatement(checkSql)) {
		    checkStmt.setString(1, username);
		    try (ResultSet rs = checkStmt.executeQuery()) {
		        if (rs.next()) {
		            throw new SQLException("Username already exists");
		        }
		    }
		}
		String salt = PasswordUtil.generateSalt();
		int iterations = 600000;
		int keyLength = 256;
		String passwordHash;
		try {
		    passwordHash = PasswordUtil.hashPassword(
		            password, salt, iterations, keyLength);
		} catch (GeneralSecurityException e) {
		    throw new SQLException("Could not hash password", e);
		}
		String sql = "INSERT INTO " + TABLE_NAME
		        + " (username, password_hash, password_salt, password_iterations, "
		        + "password_key_length, first_name, last_name) "
		        + "VALUES (?, ?, ?, ?, ?, ?, ?)";
		try (Connection connection = Database.getConnection();
		     PreparedStatement stmt = connection.prepareStatement(sql)) {
		    stmt.setString(1, username);
		    stmt.setString(2, passwordHash);
		    stmt.setString(3, salt);
		    stmt.setInt(4, iterations);
		    stmt.setInt(5, keyLength);
		    stmt.setString(6, firstName);
		    stmt.setString(7, lastName);
		    stmt.executeUpdate();
		    return new User(username, null, firstName, lastName);
		}
	}
	@Override
	public void updateUser(String username, String firstName, String lastName) throws SQLException {
	    String sql = "UPDATE " + TABLE_NAME
	            + " SET first_name = ?, last_name = ?"
	            + " WHERE LOWER(username) = LOWER(?)";
	    try (Connection connection = Database.getConnection();
	         PreparedStatement stmt = connection.prepareStatement(sql)) {
	        stmt.setString(1, firstName);
	        stmt.setString(2, lastName);
	        stmt.setString(3, username);
	        stmt.executeUpdate();
	    }
	}
	
	@Override
	public void updatePassword(String username, String currentPassword, String newPassword) throws SQLException {
	    String sql = "SELECT password_hash, password_salt, password_iterations, password_key_length "
	            + "FROM " + TABLE_NAME
	            + " WHERE LOWER(username) = LOWER(?)";
	    try (Connection connection = Database.getConnection();
	         PreparedStatement stmt = connection.prepareStatement(sql)) {
	        stmt.setString(1, username);
	        try (ResultSet rs = stmt.executeQuery()) {
	            if (!rs.next()) {
	                throw new SQLException("User not found");
	            }
	            String storedHash = rs.getString("password_hash");
	            String storedSalt = rs.getString("password_salt");
	            int iterations = rs.getInt("password_iterations");
	            int keyLength = rs.getInt("password_key_length");
	            try {
	                if (!PasswordUtil.verifyPassword(
	                        currentPassword,
	                        storedHash,
	                        storedSalt,
	                        iterations,
	                        keyLength)) {
	                    throw new SQLException("Current password is incorrect");
	                }
	                if (PasswordUtil.verifyPassword(
	                        newPassword,
	                        storedHash,
	                        storedSalt,
	                        iterations,
	                        keyLength)) {
	                    throw new SQLException("New password must be different from current password");
	                }
	                String newSalt = PasswordUtil.generateSalt();
	                String newHash = PasswordUtil.hashPassword(
	                        newPassword,
	                        newSalt,
	                        iterations,
	                        keyLength);
	                String updateSql = "UPDATE " + TABLE_NAME
	                        + " SET password_hash = ?, password_salt = ?, "
	                        + "password_iterations = ?, password_key_length = ? "
	                        + "WHERE LOWER(username) = LOWER(?)";
	                try (PreparedStatement updateStmt = connection.prepareStatement(updateSql)) {
	                    updateStmt.setString(1, newHash);
	                    updateStmt.setString(2, newSalt);
	                    updateStmt.setInt(3, iterations);
	                    updateStmt.setInt(4, keyLength);
	                    updateStmt.setString(5, username);
	                    updateStmt.executeUpdate();
	                }
	            } catch (GeneralSecurityException e) {
	                throw new SQLException("Could not update password", e);
	            }
	        }
	    }
	}
}
