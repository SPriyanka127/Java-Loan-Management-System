package controller;

import java.sql.SQLException;
import javafx.fxml.FXML;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.Pane;
import javafx.scene.paint.Color;
import javafx.stage.Stage;
import model.Model;
import model.User;

public class SignupController {
	@FXML
	private TextField username;
	@FXML
	private TextField password;
	@FXML
	private TextField firstName;
	@FXML
	private TextField lastName;
	@FXML
	private Button createUser;
	@FXML
	private Button close;
	@FXML
	private Label status;	
	private Stage stage;
	private Stage parentStage;
	private Model model;	
	public SignupController(Stage parentStage, Model model) {
		this.stage = new Stage();
		this.parentStage = parentStage;
		this.model = model;
	}

	@FXML
	public void initialize() {
		// Validates the input and create an account when requested
		createUser.setOnAction(event -> {
			String firstNameText = firstName.getText().trim();
			String lastNameText = lastName.getText().trim();
			String usernameText = username.getText().trim();
			String passwordText = password.getText();
			if (usernameText.length() < 3 || usernameText.length() > 20) {
			    status.setText("Username must be 3–20 characters");
			    status.setTextFill(Color.RED);
			    return;
			}
			if (!usernameText.matches("[A-Za-z0-9_]+")) {
			    status.setText("Username may contain only letters, digits and underscores");
			    status.setTextFill(Color.RED);
			    return;
			}
			if (passwordText.length() < 8) {
			    status.setText("Password must be at least 8 characters");
			    status.setTextFill(Color.RED);
			    return;
			}
			if (passwordText.matches(".*\\s.*")) {
			    status.setText("Password must not contain whitespace");
			    status.setTextFill(Color.RED);
			    return;
			}
			if (!passwordText.matches("[A-Za-z0-9!@#$%^&*?._-]+")) {
			    status.setText("Password contains invalid characters");
			    status.setTextFill(Color.RED);
			    return;
			}
			if (!passwordText.matches(".*[A-Z].*")
			        || !passwordText.matches(".*[a-z].*")
			        || !passwordText.matches(".*[0-9].*")
			        || !passwordText.matches(".*[!@#$%^&*?._-].*")) {
			    status.setText("Password must include uppercase, lowercase, digit and special character");
			    status.setTextFill(Color.RED);
			    return;
			}
			if (!usernameText.isEmpty() && !password.getText().isEmpty()&& !firstNameText.isEmpty() && !lastNameText.isEmpty()) {
				if (firstNameText.length() > 50 || lastNameText.length() > 50) {
				    status.setText("First name and last name must be 1–50 characters");
				    status.setTextFill(Color.RED);
				    return;
				}
				if (!firstNameText.matches("[A-Za-z]+([ '-][A-Za-z]+)*")
				        || !lastNameText.matches("[A-Za-z]+([ '-][A-Za-z]+)*")) {
				    status.setText("Names may contain letters, spaces, hyphens and apostrophes only");
				    status.setTextFill(Color.RED);
				    return;
				}
				// Ask DAO to create new user account				User user;
				try {
					User user = model.getUserDao().createUser(usernameText,passwordText,firstNameText,lastNameText);
					if (user != null) {
						status.setText("Created " + user.getUsername());
						status.setTextFill(Color.GREEN);
					} else {
						status.setText("Cannot create user");
						status.setTextFill(Color.RED);
					}
				} catch (SQLException e) {
					status.setText(e.getMessage());
					status.setTextFill(Color.RED);
				}
				
			} else {
				status.setText("Empty username or password");
				status.setTextFill(Color.RED);
			}
		});
		// Close signup and return to the login screen
		close.setOnAction(event -> {
			stage.close();
			parentStage.show();
		});
	}
	
	public void showStage(Pane root) {
		Scene scene = new Scene(root, 500, 500);
		stage.setScene(scene);
		stage.setResizable(false);
		stage.setTitle("Sign up");
		stage.show();
	}
}
