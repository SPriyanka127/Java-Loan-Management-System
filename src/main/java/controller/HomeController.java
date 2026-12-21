package controller;

import javafx.fxml.FXML;
import javafx.scene.Scene;
import javafx.scene.control.MenuItem;
import javafx.scene.layout.Pane;
import javafx.stage.Stage;
import model.Model;
import javafx.scene.control.Alert;
import javafx.scene.control.Alert.AlertType;
import model.User;
import javafx.scene.control.ButtonType;
import javafx.scene.control.TextField;
import javafx.scene.control.Label;
import javafx.scene.layout.GridPane;
import java.sql.SQLException;
import java.io.IOException;
import javafx.fxml.FXMLLoader;
import javafx.scene.layout.VBox;
import javafx.scene.control.PasswordField;

public class HomeController {
	private Model model;
	private Stage stage;
	private Stage parentStage;
	@FXML
	private MenuItem viewProfile; //Corresponds to the Menu item "viewProfile" in HomeView.fxml
	@FXML
	private MenuItem updateProfile; //Corresponds to the Menu item "updateProfile" in HomeView.fxml
	@FXML
	private MenuItem changePassword;
	@FXML
	private MenuItem logout;
	@FXML
	private Label welcomeMessage;
	@FXML
	private MenuItem manageLoans;
	public HomeController(Stage parentStage, Model model) {
		this.stage = new Stage();
		this.parentStage = parentStage;
		this.model = model;
	}
	
	@FXML
	public void initialize() {
		
		//View Profile
	    viewProfile.setOnAction(event -> {
	        User user = model.getCurrentUser();
	        if (user != null) {
	            Alert alert = new Alert(AlertType.INFORMATION);
	            alert.setTitle("My Profile");
	            alert.setHeaderText(null);
	            alert.setContentText(
	                    "Username: " + user.getUsername()
	                    + "\nFirst Name: " + user.getFirstName()
	                    + "\nLast Name: " + user.getLastName()
	            );
	            alert.showAndWait();
	        }
	    });
	    
	    //Updating profile details
	    updateProfile.setOnAction(event -> {
	        User user = model.getCurrentUser();
	        if (user != null) {
	            TextField firstNameField = new TextField(user.getFirstName());
	            TextField lastNameField = new TextField(user.getLastName());

	            GridPane grid = new GridPane();
	            grid.setHgap(10);
	            grid.setVgap(10);
	            grid.add(new Label("First Name:"), 0, 0);
	            grid.add(firstNameField, 1, 0);
	            grid.add(new Label("Last Name:"), 0, 1);
	            grid.add(lastNameField, 1, 1);

	            Alert alert = new Alert(AlertType.CONFIRMATION);
	            alert.setTitle("Update My Profile");
	            alert.setHeaderText("Edit your profile");
	            alert.getDialogPane().setContent(grid);
	            if (alert.showAndWait().orElse(ButtonType.CANCEL) == ButtonType.OK) {
	                String firstName = firstNameField.getText().trim();
	                String lastName = lastNameField.getText().trim();
	                if (firstName.isEmpty() || lastName.isEmpty()) {
	                    Alert error = new Alert(AlertType.ERROR);
	                    error.setTitle("Invalid Profile");
	                    error.setHeaderText(null);
	                    error.setContentText("First name and last name are required.");
	                    error.showAndWait();
	                    return;
	                }
	                if (firstName.length() > 50 || lastName.length() > 50) {
	                    Alert error = new Alert(AlertType.ERROR);
	                    error.setTitle("Invalid Profile");
	                    error.setHeaderText(null);
	                    error.setContentText("First name and last name must be 1–50 characters.");
	                    error.showAndWait();
	                    return;
	                }
	                if (!firstName.matches("[A-Za-z]+([ '-][A-Za-z]+)*")
	                        || !lastName.matches("[A-Za-z]+([ '-][A-Za-z]+)*")) {
	                    Alert error = new Alert(AlertType.ERROR);
	                    error.setTitle("Invalid Profile");
	                    error.setHeaderText(null);
	                    error.setContentText(
	                            "Names may contain letters, spaces, hyphens and apostrophes only.");
	                    error.showAndWait();
	                    return;
	                }
	                try {
	                    model.getUserDao().updateUser(user.getUsername(), firstName, lastName);
	                    user.setFirstName(firstName);
	                    user.setLastName(lastName);
	                    welcomeMessage.setText("Welcome, " + user.getFirstName() + " " + user.getLastName() + "!");
	                    Alert success = new Alert(AlertType.INFORMATION);
	                    success.setTitle("Profile Updated");
	                    success.setHeaderText(null);
	                    success.setContentText("Your profile has been updated.");
	                    success.showAndWait();
	                } catch (SQLException e) {
	                    Alert error = new Alert(AlertType.ERROR);
	                    error.setTitle("Update Failed");
	                    error.setHeaderText(null);
	                    error.setContentText(e.getMessage());
	                    error.showAndWait();
	                }
	            }
	        }
	    });
	    
	    //Password Validation checks before requesting the updates
	    changePassword.setOnAction(event -> {
	        User user = model.getCurrentUser();
	        if (user != null) {
	        	PasswordField currentPasswordField = new PasswordField();
	        	PasswordField newPasswordField = new PasswordField();
	        	PasswordField confirmPasswordField = new PasswordField();
	            GridPane grid = new GridPane();
	            grid.setHgap(10);
	            grid.setVgap(10);
	            grid.add(new Label("Current Password:"), 0, 0);
	            grid.add(currentPasswordField, 1, 0);
	            grid.add(new Label("New Password:"), 0, 1);
	            grid.add(newPasswordField, 1, 1);
	            grid.add(new Label("Confirm Password:"), 0, 2);
	            grid.add(confirmPasswordField, 1, 2);
	            Alert alert = new Alert(AlertType.CONFIRMATION);
	            alert.setTitle("Change Password");
	            alert.setHeaderText("Enter your new password");
	            alert.getDialogPane().setContent(grid);

	            if (alert.showAndWait().orElse(ButtonType.CANCEL) == ButtonType.OK) {
	                String currentPassword = currentPasswordField.getText();
	                String newPassword = newPasswordField.getText();
	                String confirmPassword = confirmPasswordField.getText();
	                if (!newPassword.equals(confirmPassword)) {
	                    Alert error = new Alert(AlertType.ERROR);
	                    error.setTitle("Invalid Password");
	                    error.setHeaderText(null);
	                    error.setContentText("New passwords do not match.");
	                    error.showAndWait();
	                    return;
	                }
	                if (newPassword.length() < 8) {
	                    Alert error = new Alert(AlertType.ERROR);
	                    error.setTitle("Invalid Password");
	                    error.setHeaderText(null);
	                    error.setContentText("Password must be at least 8 characters.");
	                    error.showAndWait();
	                    return;
	                }
	                if (newPassword.matches(".*\\s.*")) {
	                    Alert error = new Alert(AlertType.ERROR);
	                    error.setTitle("Invalid Password");
	                    error.setHeaderText(null);
	                    error.setContentText("Password must not contain whitespace.");
	                    error.showAndWait();
	                    return;
	                }
	                if (!newPassword.matches("[A-Za-z0-9!@#$%^&*?._-]+")) {
	                    Alert error = new Alert(AlertType.ERROR);
	                    error.setTitle("Invalid Password");
	                    error.setHeaderText(null);
	                    error.setContentText("Password contains invalid characters.");
	                    error.showAndWait();
	                    return;
	                }
	                if (!newPassword.matches(".*[A-Z].*")
	                        || !newPassword.matches(".*[a-z].*")
	                        || !newPassword.matches(".*[0-9].*")
	                        || !newPassword.matches(".*[!@#$%^&*?._-].*")) {

	                    Alert error = new Alert(AlertType.ERROR);
	                    error.setTitle("Invalid Password");
	                    error.setHeaderText(null);
	                    error.setContentText(
	                            "Password must include uppercase, lowercase, digit and special character.");
	                    error.showAndWait();
	                    return;
	                }
	                try {
	                    model.getUserDao().updatePassword(
	                            user.getUsername(),
	                            currentPassword,
	                            newPassword);
	                    Alert success = new Alert(AlertType.INFORMATION);
	                    success.setTitle("Password Updated");
	                    success.setHeaderText(null);
	                    success.setContentText("Your password has been changed successfully.");
	                    success.showAndWait();
	                } catch (SQLException e) {
	                    Alert error = new Alert(AlertType.ERROR);
	                    error.setTitle("Password Update Failed");
	                    error.setHeaderText(null);
	                    error.setContentText(e.getMessage());
	                    error.showAndWait();
	                }
	            }
	        }
	    });
	    
	    //Clear the login user and return to the previous screen
	    logout.setOnAction(event -> {
	        model.setCurrentUser(null);
	        stage.close();
	        parentStage.show();
	    });
	    
	    // Display a greeting using the current user's name.
	    User user = model.getCurrentUser();
	    if (user != null) {
	        welcomeMessage.setText(
	            "Welcome, " + user.getFirstName() + " " + user.getLastName() + "!"
	        );
	    }	
	    
	    //Open loan management screen and hide the Home Window
	    manageLoans.setOnAction(event -> {
	        try {
	            FXMLLoader loader = new FXMLLoader(getClass().getResource("/view/LoanView.fxml"));
	            LoanController loanController = new LoanController(stage, model);
	            loader.setController(loanController);
	            VBox root = loader.load();
	            loanController.showStage(root);
	            stage.hide();
	        } catch (IOException e) {
	            e.printStackTrace();
	        }
	    });
	}
	
	//Configure and display Home Window
	public void showStage(Pane root) {
		Scene scene = new Scene(root, 500, 300);
		stage.setScene(scene);
		stage.setResizable(false);
		stage.setTitle("Home");
		stage.show();
	}
}
