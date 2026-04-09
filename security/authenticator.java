package security;

public class Authenticator {

    private static final String VALID_USERNAME = "admin";
    private static final String VALID_PASSWORD = "1234";

    public boolean authenticateUser(String username, String password) {
        if (username == null || password == null) return false;
        return VALID_USERNAME.equals(username.trim()) &&
               VALID_PASSWORD.equals(password.trim());
    }
}