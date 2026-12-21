package dao;

import static org.junit.jupiter.api.Assertions.*;
import java.nio.file.Files;
import java.nio.file.Path;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import model.User;

class UserDaoTest {

	private Path testDatabase;
    private UserDao userDao;

    @BeforeEach
    void setUp() throws Exception {
        testDatabase = Files.createTempFile("a2-user-test-", ".db");
        System.setProperty("app.db.url",
                "jdbc:sqlite:" + testDatabase.toAbsolutePath());

        userDao = new UserDaoImpl();
        userDao.setup();
    }

    @AfterEach
    void tearDown() throws Exception {
        System.clearProperty("app.db.url");
        Files.deleteIfExists(testDatabase);
    }
    
    @Test
    void testValidUserCreation() throws Exception {
        User user = new User("testuser", "Test123!", "Test", "User");
        User created = userDao.createUser(
                user.getUsername(),
                "Test123!",
                user.getFirstName(),
                user.getLastName());
        assertNotNull(created);
        assertEquals("testuser", created.getUsername());
        assertEquals("Test", created.getFirstName());
        assertEquals("User", created.getLastName());
        User loggedIn = userDao.getUser("testuser", "Test123!");
        assertNotNull(loggedIn);
        assertEquals("testuser", loggedIn.getUsername());
    }
    
    @Test
    void testUsernameIsCaseInsensitive() throws Exception {
        userDao.createUser(
                "TestUser",
                "Test123!",
                "Test",
                "User");
        User loggedIn = userDao.getUser("testuser", "Test123!");
        assertNotNull(loggedIn);
        assertEquals("TestUser", loggedIn.getUsername());
    }
    
    @Test
    void testNonExistentUsernameIsRejected() throws Exception {
        User loggedIn = userDao.getUser(
                "doesnotexist",
                "Test123!");

        assertNull(loggedIn);
    }
    
    @Test
    void testDuplicateUsernameIsRejected() throws Exception {
        userDao.createUser(
                "testuser",
                "Test123!",
                "Test",
                "User");
        assertThrows(
                Exception.class,
                () -> userDao.createUser(
                        "testuser",
                        "Other123!",
                        "Other",
                        "User"));
    }
    
    @Test
    void testCorrectPasswordIsAccepted() throws Exception {
        userDao.createUser(
                "testuser",
                "Test123!",
                "Test",
                "User");
        User loggedIn = userDao.getUser(
                "testuser",
                "Test123!");
        assertNotNull(loggedIn);
        assertEquals("testuser", loggedIn.getUsername());
    }
    
    @Test
    void testIncorrectPasswordIsRejected() throws Exception {
        userDao.createUser(
                "testuser",
                "Test123!",
                "Test",
                "User");
        User loggedIn = userDao.getUser(
                "testuser",
                "Wrong123!");
        assertNull(loggedIn);
    }
    
    @Test
    void testPasswordUpdateWorks() throws Exception {
        userDao.createUser(
                "testuser",
                "Test123!",
                "Test",
                "User");
        userDao.updatePassword(
                "testuser",
                "Test123!",
                "Newpass1@");
        User loggedIn = userDao.getUser(
                "testuser",
                "Newpass1@");
        assertNotNull(loggedIn);
        assertEquals("testuser", loggedIn.getUsername());
    }
    
    @Test
    void testOldPasswordNoLongerWorksAfterUpdate() throws Exception {
        userDao.createUser(
                "testuser",
                "Test123!",
                "Test",
                "User");
        userDao.updatePassword(
                "testuser",
                "Test123!",
                "Newpass1@");
        User loggedIn = userDao.getUser(
                "testuser",
                "Test123!");
        assertNull(loggedIn);
    }
}
