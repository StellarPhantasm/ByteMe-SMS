package util;

import java.util.HashMap;

public class SessionManager {
    private static final HashMap<String, String> session = new HashMap<>();

    public static void startSession(String username, String role) {
        session.put("username", username);
        session.put("role", role);
    }

    public static String getUsername() {
        return session.get("username");
    }

    public static String getRole() {
        return session.get("role");
    }

    public static void clear() {
        session.clear();
    }
    
    public static void setUsername(String newUsername) {
        session.put("username", newUsername);
    }

}