# Java Loan Management System

A desktop-based loan management application developed using Java and JavaFX. The application allows users to manage items they lend to others, maintain loan records, track due dates, and monitor returned and overdue items.

The project was developed to practise Java application development, object-oriented programming, database integration, user authentication, and building a desktop application with a graphical user interface.

## Overview

The application provides a simple way to keep track of borrowed and lent items without relying on manual record keeping.

Users can register an account, log in, and manage their own loan records. Each loan contains information such as the item code, item name, borrower name, category, loan date, due date, return date, and additional notes.

The application automatically determines the status of each loan based on its due date and return date. Users can also update their profile, change their password, and export their loan records for reference.

## Application Features

### 1. User Registration and Authentication

Users can create an account by providing their first name, last name, username, and password.

The registration process includes validation to ensure:
- First and last names contain valid characters and meet the required length.
- Usernames are between 3 and 20 characters and contain only letters, numbers, and underscores.
- Passwords meet the minimum length and complexity requirements.
- Duplicate usernames are not accepted.

Registered users can log in using their username and password. Authentication is handled through the user data access layer.

### 2. Profile Management

After logging in, users can access their profile through the home screen.

The profile section supports:
- Viewing account details.
- Updating first and last names.
- Changing the account password.
- Logging out of the application.

Password changes require the current password to be verified before a new password is accepted. The application also checks the new password against its complexity requirements and prevents users from reusing their existing password.

### 3. Loan Management

Users can manage their loan records through the loan management screen.

Each loan record contains:
- Loan ID
- Item code
- Item name
- Borrower name
- Item category
- Loan date
- Due date
- Return date
- Additional notes

The available operations include:

- **Add Loan:** Create a new record with item and borrower information.
- **View Loans:** Display loan records belonging to the currently logged-in user.
- **Edit Loan:** Update the details of an active loan.
- **Return Loan:** Mark an item as returned by recording its return date.
- **Delete Loan:** Remove a loan record after confirmation.
- **Refresh:** Reload loan information from the database.

Returned loans cannot be edited or marked as returned again.

### 4. Loan Status Tracking

Loan statuses are calculated automatically rather than entered manually.

The application uses the due date and return date to determine the current status:

- **On Loan:** The item has not been returned and its due date has not passed.
- **Overdue:** The item has not been returned and the current date is after its due date.
- **Returned:** A return date has been recorded.

This makes it easier to identify items that need to be returned and distinguish them from completed loans.

### 5. Loan Validation and Data Integrity

Validation is applied when creating and updating loan records.

Some of the checks include:
- Required item and borrower information.
- Item code format and length restrictions.
- Maximum lengths for item names, borrower names, and notes.
- Selection of a valid item category.
- Due date cannot be earlier than the loan date.
- Duplicate active item codes are prevented for the same user.

The application also allows an item code to be reused once its previous active loan has been returned.

### 6. Export Loan Records

Users can export their loan records to a text file using the application's file chooser.

The exported file includes account information, export date, and loan details such as item information, borrower, dates, notes, and current loan status.

The export uses UTF-8 encoding.

## Technical Implementation

### Application Structure

The application separates its responsibilities across different components:

- **Model:** Contains the application data and maintains the current logged-in user.
- **View:** Uses JavaFX and FXML to define the desktop application's interface.
- **Controller:** Handles user interactions, input validation, navigation, and communication with the model.
- **DAO (Data Access Object):** Handles database operations for users and loans.

This separation helps keep the user interface, application logic, and database operations organised and easier to maintain.

### Database Integration

SQLite is used to store application data, with JDBC handling database connectivity.

The application manages two main tables:

**Users**

Stores user account information, including:
- Username
- Password hash and salt
- Password hashing configuration
- First name
- Last name

**Loans**

Stores loan records, including:
- Loan ID
- Owner username
- Item details
- Borrower details
- Loan and due dates
- Return date
- Notes

Each loan is associated with its owner's username through a foreign key relationship.

The database setup is handled through the DAO layer when the application starts. The default database connection URL is `jdbc:sqlite:application.db`, and a custom URL can be supplied through the `app.db.url` system property.

Prepared statements are used for database operations.

### Password Security

Passwords are never stored as plain-text values.

The application uses PBKDF2 with HMAC-SHA256 for password hashing, with:
- 600,000 iterations.
- A randomly generated 16-byte salt for each password.
- A 256-bit derived key.
- Secure password comparison using `MessageDigest.isEqual`.

When a user logs in, the entered password is verified against the stored password hash and salt.

This provides a more secure approach to password storage than storing passwords directly in the database.

## Technologies Used

| Technology | Usage |
|---|---|
| Java 21 | Application logic and object-oriented programming |
| JavaFX | Desktop graphical user interface |
| FXML | Defining application screens |
| SQLite | Local database storage |
| JDBC | Database connectivity and SQL operations |
| JUnit 5 | Unit testing |
| Eclipse IDE | Development environment |

## Testing

The project includes JUnit 5 tests for the user and loan data access layers. Tests use temporary SQLite databases to keep test data separate.

**UserDaoTest** covers:
- Account creation and login.
- Case-insensitive username lookup.
- Duplicate username prevention.
- Correct and incorrect password verification.
- Password update functionality.
- Rejection of the old password after a password change.

**LoanDaoTest** covers:
- Loan creation and retrieval.
- Loan ordering.
- Preventing users from accessing another user's loans.
- Duplicate active item code detection.
- Reusing an item code after a loan is returned.
- Recording the return date.
- Preventing users from returning another user's loan.

## Running the Application

### Prerequisites

- Java Development Kit (JDK) 21.
- Eclipse IDE.
- JavaFX libraries.
- SQLite JDBC driver.
- JUnit 5 (for running tests).

### Setup

1. Clone the repository:

   ```bash
   git clone https://github.com/SPriyanka127/Java-Loan-Management-System.git
   ```

2. Open Eclipse and select **File → Import → Existing Projects into Workspace**.

3. Browse to the cloned project directory and import it.

4. Ensure the required JavaFX and SQLite JDBC libraries are configured in the project's Java Build Path.

5. Locate `Main.java` in the project.

6. Right-click and select **Run As → Java Application**.

The JavaFX desktop application will launch, and you can register a new account to start using the application.

### Running Tests

To run the included tests, ensure JUnit 5 is available in the project's build path.

Right-click either test class and select **Run As → JUnit Test**.

## Future Improvements

Some possible enhancements for future development include:
- Adding search and filtering options for loan records.
- Introducing dashboard summaries for active, overdue, and returned loans.
- Supporting CSV and PDF exports.
- Adding automated reminders for upcoming due dates.
- Improving the application's interface and user experience.

## Author
**S Priyanka**

GitHub: [SPriyanka127](https://github.com/SPriyanka127)
