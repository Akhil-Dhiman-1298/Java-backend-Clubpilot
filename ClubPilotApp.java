import java.util.*;
public class ClubPilotApp {
    static Scanner sc = new Scanner(System.in);
    static Map<String, String> users = new HashMap<>();
    static Map<String, String> displayNames = new HashMap<>();
    static Map<String, String> emails = new HashMap<>();
    static Map<String, String> roles = new HashMap<>();
    static String currentUser = null;
    public static void main(String[] args){
        DatabaseManager.loadUsers();
        if (users.isEmpty()) {
            DatabaseManager.saveUser("admin", "686admin123", "Admin", "admin@clubpilot.com", "admin");
            DatabaseManager.saveUser("lead1", "686leader123", "Team Lead", "lead1@clubpilot.com", "lead");
            DatabaseManager.saveUser("user1", "686user1", "User One", "user1@clubpilot.com", "member");
            DatabaseManager.saveUser("user2", "686user2", "User Two", "user2@clubpilot.com", "member");
            DatabaseManager.saveUser("user3", "686user3", "User Three", "user3@clubpilot.com", "member");
            DatabaseManager.loadUsers();
        }
        System.out.println("\nClubpilot-Login");
        System.out.println("(Type 'new' at Username to create an account)");
        if(!login()){
            return;
        }

        while (true){
            System.out.println("\nClubpilot Main Menu");
            System.out.println("1) Events Module");
            System.out.println("2) Tasks Module");
            System.out.println("3) My Profile");

            if (isAdmin()) {
                System.out.println("4) Members");
                System.out.println("5) Admin Panel");
                System.out.println("6) Logout");
                System.out.println("7) Exit");
            } 
            else {
                System.out.println("4) Logout");
                System.out.println("5) Exit");
            }

            System.out.print("Choice: ");
            String choice = sc.nextLine().trim();

            if (choice.equals("1")) {
                CentralBackend.startEvents();
            } 
            else if (choice.equals("2")) {
                TaskManagementApp.startTasks();
            } 
            else if (choice.equals("3")) {
                ProfileMenu.show(sc);
            } 
            else if (isAdmin() && choice.equals("4")) {
                MembersMenu.show(sc);
            } 
            else if (isAdmin() && choice.equals("5")) {
                AdminPanel.show(sc);
            } 
            else if ((isAdmin() && choice.equals("6")) || (!isAdmin() && choice.equals("4"))) {
                currentUser = null;
                System.out.println("Logged out.\n");
                if (!login()) {
                    return;
                }
            } 
            else if ((isAdmin() && choice.equals("7")) || (!isAdmin() && choice.equals("5"))) {
                System.out.println("Bye!");
                return;
            } 
            else {
                System.out.println("Invalid choice.");
            }
        }
    }

    public static boolean isManager() {
        String r = roles.get(currentUser);
        return "admin".equals(r) || "lead".equals(r);
    }

    public static boolean isAdmin() {
        return "admin".equals(roles.get(currentUser));
    }

    public static String getRole(String username) {
        return roles.getOrDefault(username, "member");
    }



    static String findUserWithRole(String role) {
        for (Map.Entry<String, String> e : roles.entrySet()) {
            if (role.equals(e.getValue())) return e.getKey();
        }
        return null;
    }


    static boolean isFixedRole(String username) {
        String r = roles.get(username);
        return "admin".equals(r) || "lead".equals(r);
    }



    static final java.util.Set<String> RESERVED = new java.util.HashSet<>(java.util.Arrays.asList("new", "exit", "cancel"));


    static String validateUsername(String name) {
        if (!name.matches("[A-Za-z0-9_]{3,20}")) {
            return "Username must be 3-20 characters: letters, numbers or underscore only (no spaces).";
        }
        if (RESERVED.contains(name.toLowerCase())) {
            return "That username is reserved. Choose another.";
        }
        for (String existing : users.keySet()) {
            if (existing.equalsIgnoreCase(name)) {
                return "Username already exists! Try another.";
            }
        }
        return null;
    }

    static String validatePassword(String pass) {
        if (pass.length() < 8) return "Password must be at least 8 characters long.";
        if (pass.length() > 30) return "Password must be at most 30 characters long.";
        if (pass.matches(".*\\s.*")) return "Password cannot contain spaces.";
        if (!pass.startsWith("686")) return "Password must start with '686' (e.g., 686mypass).";
        return null;
    }

    static String validateEmail(String email) {
        if (email.length() > 60 || !email.matches("[a-z0-9._%+-]+@[a-z0-9-]+(\\.[a-z0-9-]+)*\\.[a-z]{2,}")) {
            return "Invalid email. Example: name@example.com";
        }
        for (String existing : emails.values()) {
            if (existing != null && existing.equalsIgnoreCase(email)) {
                return "That email is already registered.";
            }
        }
        return null;
    }


    static void register() {
        System.out.println("\n--- Create account (type 'cancel' at any prompt to go back) ---");

        String newUser;
        while (true) {
            System.out.print("Choose a username: ");
            newUser = sc.nextLine().trim();
            if (newUser.equalsIgnoreCase("cancel")) { System.out.println("Registration cancelled."); return; }
            String err = validateUsername(newUser);
            if (err == null) break;
            System.out.println(err);
        }

        String newPass;
        while (true) {
            System.out.print("Choose a password: ");
            newPass = sc.nextLine().trim();
            if (newPass.equalsIgnoreCase("cancel")) { System.out.println("Registration cancelled."); return; }
            String err = validatePassword(newPass);
            if (err != null) { System.out.println(err); continue; }

            System.out.print("Confirm password: ");
            String confirm = sc.nextLine().trim();
            if (confirm.equalsIgnoreCase("cancel")) { System.out.println("Registration cancelled."); return; }
            if (!newPass.equals(confirm)) {
                System.out.println("Passwords do not match! Try again.");
                continue;
            }
            break;
        }

        String newEmail;
        while (true) {
            System.out.print("Enter email: ");
            newEmail = sc.nextLine().trim().toLowerCase();
            if (newEmail.equals("cancel")) { System.out.println("Registration cancelled."); return; }
            String err = validateEmail(newEmail);
            if (err == null) break;
            System.out.println(err);
        }


        if (!DatabaseManager.registerUser(newUser, newPass, newUser, newEmail, "member")) {
            System.out.println("Account was NOT created. Please try again.");
            return;
        }
        users.put(newUser, newPass);
        displayNames.put(newUser, newUser);
        emails.put(newUser, newEmail);
        roles.put(newUser, "member");
        System.out.println("Account created successfully! You can now login.");
    }

    static boolean login() {
        while (true) {

            System.out.print("Username(or 'exit', or 'new' to register): ");
            String u = sc.nextLine().trim();
            if (u.equalsIgnoreCase("exit")) {
                return false;
            }

            if (u.equalsIgnoreCase("new")) {
                register();
                continue;
            }

            System.out.print("Password: ");
            String p = sc.nextLine().trim();

            if (users.containsKey(u) && users.get(u).equals(p)) {
                System.out.println("\nLogin successful! Role: " + getRole(u));
                currentUser = u;
                return true;
            } else {
                System.out.println("Invalid credentials, try again.");
            }
        }
    }
}