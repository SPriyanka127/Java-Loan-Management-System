package model;

import java.sql.SQLException;
import dao.UserDao;
import dao.UserDaoImpl;
import dao.LoanDao;
import dao.LoanDaoImpl;

public class Model {
	private UserDao userDao;
	private User currentUser; 
	private LoanDao loanDao;
	
	// Initialize the DAO implementations used to access stored data.
	public Model() {
		userDao = new UserDaoImpl();
		loanDao = new LoanDaoImpl();
	}
	
	// Set up the database tables and storage required by both DAOs.
	public void setup() throws SQLException {
		userDao.setup();
		loanDao.setup();
	}
	public UserDao getUserDao() {
		return userDao;
	}
	
	public User getCurrentUser() {
		return this.currentUser;
	}
	
	public void setCurrentUser(User user) {
		currentUser = user;
	}
	
	public LoanDao getLoanDao() {
	    return loanDao;
	}
}
