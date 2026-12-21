package controller;

import java.util.List;

import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Alert.AlertType;
import javafx.scene.control.Button;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.stage.Stage;
import model.Loan;
import model.Model;
import javafx.scene.layout.Pane;
import javafx.scene.control.ButtonType;
import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.time.LocalDate;
import javafx.stage.FileChooser;

public class LoanController {

    private Stage stage;
    private Stage parentStage;
    private Model model;

    @FXML
    private TableView<Loan> loanTable;
    @FXML
    private TableColumn<Loan, Integer> loanIdColumn;
    @FXML
    private TableColumn<Loan, String> itemCodeColumn;
    @FXML
    private TableColumn<Loan, String> itemNameColumn;
    @FXML
    private TableColumn<Loan, String> borrowerColumn;
    @FXML
    private TableColumn<Loan, String> categoryColumn;
    @FXML
    private TableColumn<Loan, String> loanDateColumn;
    @FXML
    private TableColumn<Loan, String> dueDateColumn;
    @FXML
    private TableColumn<Loan, String> returnDateColumn;
    @FXML 
    private TableColumn<Loan, String> statusColumn;
    @FXML
    private TableColumn<Loan, String> noteColumn;
    @FXML
    private Button addLoan;
    @FXML
    private Button editLoan;
    @FXML
    private Button returnLoan;
    @FXML
    private Button deleteLoan;
    @FXML 
    private Button refresh;
    @FXML 
    private Button exportLoans;
    @FXML
    private Button back;

    public LoanController(Stage parentStage, Model model) {
        this.stage = new Stage();
        this.parentStage = parentStage;
        this.model = model;
    }

    @FXML
    public void initialize() {
    	// Load the loans
        loadLoans();
        // Reload the loan table with the latest data.
        refresh.setOnAction(event -> {
            loadLoans();
        });
        // Export the loan records to a file.
        exportLoans.setOnAction(event -> {
            exportLoans();
        });
        // Open the form to create a new loan.
        addLoan.setOnAction(event -> {
        	showLoanForm(null);
        });
        // Edit the selected loan if it exists and has not been returned.
        editLoan.setOnAction(event -> {
            Loan selectedLoan = loanTable.getSelectionModel().getSelectedItem();
            if (selectedLoan == null) {
                showError("Please select a loan to edit.");
                return;
            }
            if (selectedLoan.getReturnDate() != null) {
                showError("A returned loan cannot be edited.");
                return;
            }
            showLoanForm(selectedLoan);
        });        
        // Mark the selected loan as returned.
        returnLoan.setOnAction(event -> {
            Loan selectedLoan = loanTable.getSelectionModel().getSelectedItem();
            if (selectedLoan == null) {
                showError("Please select a loan to return.");
                return;
            }
            if (selectedLoan.getReturnDate() != null) {
                showError("This loan has already been returned.");
                return;
            }
            try {
                String username = model.getCurrentUser().getUsername();
                model.getLoanDao().returnLoan(
                        selectedLoan.getLoanId(),
                        username);
                loadLoans();
            } catch (Exception e) {
                showError(e.getMessage());
            }
        });
        // Delete the selected loan after the user confirms the action.
        deleteLoan.setOnAction(event -> {
            Loan selectedLoan = loanTable.getSelectionModel().getSelectedItem();
            if (selectedLoan == null) {
                showError("Please select a loan to delete.");
                return;
            }
            Alert confirmation = new Alert(AlertType.CONFIRMATION);
            confirmation.setTitle("Delete Loan");
            confirmation.setHeaderText(null);
            confirmation.setContentText(
                    "Are you sure you want to delete Loan ID "
                    + selectedLoan.getLoanId() + "?");
            if (confirmation.showAndWait().orElse(ButtonType.CANCEL)
                    == ButtonType.OK) {
                try {
                    String username = model.getCurrentUser().getUsername();
                    model.getLoanDao().deleteLoan(
                            selectedLoan.getLoanId(),
                            username);
                    loadLoans();
                } catch (Exception e) {
                    showError(e.getMessage());
                }
            }
        });
        // Close the loan screen and return to the Home screen
        back.setOnAction(event -> {
            stage.close();
            parentStage.show();
        });
    }

    private void loadLoans() {
        try {
            String username = model.getCurrentUser().getUsername();
            List<Loan> loans = model.getLoanDao().getLoans(username);
            loanTable.setItems(FXCollections.observableArrayList(loans));            
            if (loans.isEmpty()) {
                loanTable.setPlaceholder(
                        new javafx.scene.control.Label(
                                "You have no loan records."));
            } else {
                loanTable.setPlaceholder(
                        new javafx.scene.control.Label(""));
            }
            loanIdColumn.setCellValueFactory(
                    data -> new javafx.beans.property.SimpleIntegerProperty(
                            data.getValue().getLoanId()).asObject());
            itemCodeColumn.setCellValueFactory(
                    data -> new javafx.beans.property.SimpleStringProperty(
                            data.getValue().getItemCode()));
            itemNameColumn.setCellValueFactory(
                    data -> new javafx.beans.property.SimpleStringProperty(
                            data.getValue().getItemName()));
            borrowerColumn.setCellValueFactory(
                    data -> new javafx.beans.property.SimpleStringProperty(
                            data.getValue().getBorrowerName()));
            categoryColumn.setCellValueFactory(
                    data -> new javafx.beans.property.SimpleStringProperty(
                            data.getValue().getCategory()));
            loanDateColumn.setCellValueFactory(
                    data -> new javafx.beans.property.SimpleStringProperty(
                            data.getValue().getLoanDate().toString()));
            dueDateColumn.setCellValueFactory(
                    data -> new javafx.beans.property.SimpleStringProperty(
                            data.getValue().getDueDate().toString()));
            returnDateColumn.setCellValueFactory(
                    data -> new javafx.beans.property.SimpleStringProperty(
                            data.getValue().getReturnDate() == null ? "-"
                                    : data.getValue().getReturnDate().toString()));
            // Determine the loan status using its return date and due date
            statusColumn.setCellValueFactory(
                    data -> {
                        Loan loan = data.getValue();
                        String status;
                        if (loan.getReturnDate() != null) {
                            status = "Returned";
                        } else if (java.time.LocalDate.now().isAfter(loan.getDueDate())) {
                            status = "Overdue";
                        } else {
                            status = "On loan";
                        }
                        return new javafx.beans.property.SimpleStringProperty(status);
                    });
            noteColumn.setCellValueFactory(
                    data -> new javafx.beans.property.SimpleStringProperty(
                            data.getValue().getNote() == null  || data.getValue().getNote().isEmpty()
                                    ? "-" : data.getValue().getNote()));
        } catch (Exception e) {
            showError(e.getMessage());
        }
    }
    
    private void exportLoans() {
        try {
            String username = model.getCurrentUser().getUsername();
            // Retrieve all loan records belonging to the logged-in user
            List<Loan> loans = model.getLoanDao().getLoans(username);
            // Allow the user to choose where to save the text file
            FileChooser fileChooser = new FileChooser();
            fileChooser.setTitle("Export All Loans");
            fileChooser.getExtensionFilters().add(
                    new FileChooser.ExtensionFilter(
                            "Text Files (*.txt)", "*.txt"));
            fileChooser.setInitialFileName("my_loans.txt");
            File file = fileChooser.showSaveDialog(stage);
            if (file == null) {
                return;
            }
            // Build the report content before writing it to the file.
            StringBuilder output = new StringBuilder();
            output.append("Loan Records").append(System.lineSeparator());
            output.append("Username: ")
                    .append(model.getCurrentUser().getUsername())
                    .append(System.lineSeparator());
            output.append("Full Name: ")
                    .append(model.getCurrentUser().getFirstName())
                    .append(" ")
                    .append(model.getCurrentUser().getLastName())
                    .append(System.lineSeparator());
            output.append("Export Date: ")
                    .append(LocalDate.now())
                    .append(System.lineSeparator());
            output.append(System.lineSeparator());
            if (loans.isEmpty()) {
                output.append("There are no loan records.")
                        .append(System.lineSeparator());
            } else {
                for (Loan loan : loans) {
                	// Calculate the current status of each loan
                    String status;
                    if (loan.getReturnDate() != null) {
                        status = "Returned";
                    } else if (LocalDate.now().isAfter(loan.getDueDate())) {
                        status = "Overdue";
                    } else {
                        status = "On loan";
                    }
                    // Add the loan details to the report.
                    output.append("Loan ID: ")
                            .append(loan.getLoanId())
                            .append(System.lineSeparator());
                    output.append("Item Code: ")
                            .append(loan.getItemCode())
                            .append(System.lineSeparator());
                    output.append("Item Name: ")
                            .append(loan.getItemName())
                            .append(System.lineSeparator());
                    output.append("Borrower: ")
                            .append(loan.getBorrowerName())
                            .append(System.lineSeparator());
                    output.append("Category: ")
                            .append(loan.getCategory())
                            .append(System.lineSeparator());
                    output.append("Loan Date: ")
                            .append(loan.getLoanDate())
                            .append(System.lineSeparator());
                    output.append("Due Date: ")
                            .append(loan.getDueDate())
                            .append(System.lineSeparator());
                    output.append("Return Date: ")
                            .append(loan.getReturnDate() == null
                                    ? "-"
                                    : loan.getReturnDate())
                            .append(System.lineSeparator());
                    output.append("Status: ")
                            .append(status)
                            .append(System.lineSeparator());

                    output.append("Note: ")
                            .append(loan.getNote() == null
                                    || loan.getNote().isEmpty()
                                            ? "-"
                                            : loan.getNote())
                            .append(System.lineSeparator());
                    output.append(System.lineSeparator());
                }
            }
            // Write the report using UTF-8 encoding.
            Files.writeString(
                    file.toPath(),
                    output.toString(),
                    StandardCharsets.UTF_8);
            showSuccess("Loans exported successfully.");
        } catch (IOException e) {
            showError("Could not export the loan records: "
                    + e.getMessage());
        } catch (Exception e) {
            showError("Could not export the loan records: "
                    + e.getMessage());
        }
    }
    
    private void showLoanForm(Loan existingLoan) {
    	// Creates a dialog for adding a new loan or editing an existing one
        javafx.scene.control.Dialog<ButtonType> dialog =
                new javafx.scene.control.Dialog<>();
        dialog.setTitle(existingLoan == null ? "New Loan" : "Edit Loan");

        javafx.scene.control.ButtonType saveButton =
                new javafx.scene.control.ButtonType(
                        "Save",
                        javafx.scene.control.ButtonBar.ButtonData.OK_DONE);        
        dialog.getDialogPane().getButtonTypes().addAll(
                saveButton, ButtonType.CANCEL);
        // Create input controls for the loan details
        javafx.scene.control.TextField itemCode = new javafx.scene.control.TextField();
        javafx.scene.control.TextField itemName = new javafx.scene.control.TextField();
        javafx.scene.control.TextField borrowerName = new javafx.scene.control.TextField();
        javafx.scene.control.ComboBox<String> category = new javafx.scene.control.ComboBox<>();
        category.getItems().addAll("Tools","Electronics","Outdoor","Other");
        javafx.scene.control.DatePicker dueDate = new javafx.scene.control.DatePicker();
        javafx.scene.control.TextArea note = new javafx.scene.control.TextArea();
        javafx.scene.layout.GridPane grid = new javafx.scene.layout.GridPane();

        grid.setHgap(10);
        grid.setVgap(10);
        grid.add(new javafx.scene.control.Label("Item code:"), 0, 0);
        grid.add(itemCode, 1, 0);
        grid.add(new javafx.scene.control.Label("Item name:"), 0, 1);
        grid.add(itemName, 1, 1);
        grid.add(new javafx.scene.control.Label("Borrower:"), 0, 2);
        grid.add(borrowerName, 1, 2);
        grid.add(new javafx.scene.control.Label("Category:"), 0, 3);
        grid.add(category, 1, 3);
        grid.add(new javafx.scene.control.Label("Due date:"), 0, 4);
        grid.add(dueDate, 1, 4);
        grid.add(new javafx.scene.control.Label("Note:"), 0, 5);
        grid.add(note, 1, 5);
        dialog.getDialogPane().setContent(grid);
        if (existingLoan == null) {
            dueDate.setValue(java.time.LocalDate.now());
        } else {
            itemCode.setText(existingLoan.getItemCode());
            itemName.setText(existingLoan.getItemName());
            borrowerName.setText(existingLoan.getBorrowerName());
            category.setValue(existingLoan.getCategory());
            dueDate.setValue(existingLoan.getDueDate());
            note.setText(existingLoan.getNote());
        }
        dialog.setResultConverter(button -> {
            if (button == saveButton) {
                String itemCodeText = itemCode.getText().trim();
                String itemNameText = itemName.getText().trim();
                String borrowerText = borrowerName.getText().trim();
                String categoryText = category.getValue();
                java.time.LocalDate dueDateValue = dueDate.getValue();
                String noteText = note.getText();
                java.time.LocalDate loanDate;
                if (existingLoan == null) {
                    loanDate = java.time.LocalDate.now();
                } else {
                    loanDate = existingLoan.getLoanDate();
                }
                String error = validateLoan(
                        itemCodeText,
                        itemNameText,
                        borrowerText,
                        categoryText,
                        loanDate,
                        dueDateValue,
                        noteText);
                if (error != null) {
                    showError(error);
                    return null;
                }            
                try {                	
                	String username = model.getCurrentUser().getUsername();
                	// Prevent duplicate active loans for the same item code.
                    boolean duplicate = model.getLoanDao().hasActiveLoanWithItemCode(username,itemCodeText,existingLoan == null ? 0 : existingLoan.getLoanId());
                    if (duplicate) {
                        showError("This item is already on loan.");
                        return null;
                    }
                	if (existingLoan == null) {
                	    Loan loan = new Loan(
                	            0,
                	            model.getCurrentUser().getUsername(),
                	            itemCodeText.toUpperCase(),
                	            itemNameText,
                	            borrowerText,
                	            categoryText,
                	            java.time.LocalDate.now(),
                	            dueDateValue,
                	            null,
                	            noteText);
                	    int loanId = model.getLoanDao().createLoan(loan);
                	    loan.setLoanId(loanId);
                	} else {                		
                		Loan updatedLoan = new Loan(
                	            existingLoan.getLoanId(),
                	            existingLoan.getOwnerUsername(),
                	            itemCodeText.toUpperCase(),
                	            itemNameText,
                	            borrowerText,
                	            categoryText,
                	            existingLoan.getLoanDate(),
                	            dueDateValue,
                	            existingLoan.getReturnDate(),
                	            noteText);
                	    model.getLoanDao().updateLoan(updatedLoan);
                	    existingLoan.setItemCode(itemCodeText.toUpperCase());
                	    existingLoan.setItemName(itemNameText);
                	    existingLoan.setBorrowerName(borrowerText);
                	    existingLoan.setCategory(categoryText);
                	    existingLoan.setDueDate(dueDateValue);
                	    existingLoan.setNote(noteText);
                	}
                	loadLoans();
                } catch (Exception e) {
                    showError(e.getMessage());
                }
            }
            return null;
        });
        dialog.showAndWait();
    }
    
    private String validateLoan(
            String itemCode,
            String itemName,
            String borrowerName,
            String category,
            java.time.LocalDate loanDate,
            java.time.LocalDate dueDate,
            String note) {
        if (itemCode == null || itemCode.trim().isEmpty()) {
            return "Item code is required.";
        }
        if (itemName == null || itemName.trim().isEmpty()) {
            return "Item name is required.";
        }
        if (borrowerName == null || borrowerName.trim().isEmpty()) {
            return "Borrower name is required.";
        }
        if (category == null) {
            return "Please select a category.";
        }
        if (dueDate == null) {
            return "Please select a due date.";
        }
        if (dueDate.isBefore(loanDate)) {
            return "Due date cannot be before the loan date.";
        }
        String cleanedItemCode = itemCode.trim();
        String cleanedItemName = itemName.trim();
        String cleanedBorrowerName = borrowerName.trim();
        if (cleanedItemCode.length() > 20) {
            return "Item code must be 1–20 characters.";
        }
        if (!cleanedItemCode.matches("[A-Za-z0-9-]+")) {
            return "Item code may contain only letters, digits and hyphens.";
        }
        if (cleanedItemName.length() > 80) {
            return "Item name must be 1–80 characters.";
        }
        if (cleanedBorrowerName.length() > 60) {
            return "Borrower name must be 1–60 characters.";
        }
        if (!category.equals("Tools")
                && !category.equals("Electronics")
                && !category.equals("Outdoor")
                && !category.equals("Other")) {
            return "Invalid category.";
        }
        if (note != null && note.length() > 250) {
            return "Note must be at most 250 characters.";
        }
        return null;
    }
    
    // Display an error alert
    private void showError(String message) {
        Alert alert = new Alert(AlertType.ERROR);
        alert.setTitle("Error");
        alert.setHeaderText(null);
        if (message == null || message.isBlank()) {
            message = "An unexpected error occurred. Your saved data has not been changed.";
        }
        alert.setContentText(message);
        alert.showAndWait();
    }
    
    // Display a confirmation after successful operation
    private void showSuccess(String message) {
        Alert alert = new Alert(AlertType.INFORMATION);
        alert.setTitle("Success");
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    public void showStage(Pane root) {
        Scene scene = new Scene(root, 900, 500);

        stage.setScene(scene);
        stage.setResizable(false);
        stage.setTitle("My Loans");
        stage.show();
    }
}