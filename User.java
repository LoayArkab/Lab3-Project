package application;

/**
 * Daniel Grushko 214731994
 * Loay Arkab 324893684
 */

/**
 * This class represents a single user and checks
 * if the username and password follow all assignment rules.
 */
public class User {
    private String username;
    private String password;

    /**
     * Creates a new User and checks that both username and password
     * meet the assignment rules. If not, throws an exception
     * with a short message describing the problem.
     */
    public User(String username, String password) throws Exception {
        // check username length
        if (username.length() > 50)
            throw new Exception("Username is too long, try something shorter");

        // check email format
        if (!isValidEmail(username))
            throw new Exception("Please enter a valid Email as username");

        // check password length
        if (password.length() < 8)
            throw new Exception("Your password is too short, add more characters");

        if (password.length() > 12)
            throw new Exception("Your password is too long, try a shorter one");

        // check password structure
        if (!isValidPassword(password))
            throw new Exception("Please enter a valid password");

        this.username = username;
        this.password = password;
    }

    /** Checks if email structure matches the assignment rules. */
    public boolean isValidEmail(String email) {
        // must start with letter/digit, include '@', valid domain, and end with at least 2 letters
        return email.matches("^[A-Za-z0-9][A-Za-z0-9._%+-]*@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$");
    }

    /**
     * Checks if password is valid.
     * Rules:
     * - Between 8–12 characters
     * - At least one letter (upper or lower case)
     * - At least one digit
     * - At least one special symbol from @#$%^&+=!^
     * - Only allowed characters (no spaces or others)
     */
    public boolean isValidPassword(String password) {
        return password.matches("^(?=.*[A-Za-z])(?=.*\\d)(?=.*[@#$%^&+=!^])[A-Za-z\\d@#$%^&+=!^]{8,12}$");
    }

    public String getUsername() { return username; }
    public String getPassword() { return password; }

    @Override
    public String toString() {
        return username + " " + password;
    }
}

