import java.util.Scanner;
import java.util.List;

public class ProfileMenu{

    public static void show(Scanner sc){
        if(ClubPilotApp.currentUser == null){
            System.out.println("Not logged in.");
            return;
        } 
        String u=ClubPilotApp.currentUser;
        while(true){
            String name=ClubPilotApp.displayNames.getOrDefault(u, u);
            String email=ClubPilotApp.emails.getOrDefault(u, "");
            String role=ClubPilotApp.getRole(u);
            System.out.println("\n===== MY PROFILE =====");
            System.out.println("Username : " + u);
            System.out.println("Name     : " + name);
            System.out.println("Email    : " + (email.isEmpty() ? "(not set)" : email));
            System.out.println("Role     : " + role);
            System.out.println("----------------------");
            System.out.println("1. Edit display name");
            System.out.println("2. Edit email");
            System.out.println("3. Change password");
            System.out.println("4. My events");
            System.out.println("5. My tasks");
            System.out.println("6. Profile completion");
            System.out.println("7. My activity summary");
            System.out.println("8. My upcoming events");
            System.out.println("9. My pending tasks");
            System.out.println("10. Delete my account");
            System.out.println("11. Back");
            System.out.print("Choice: ");
            String choice=sc.nextLine().trim();

            if(choice.equals("1")){
                System.out.print("New name: ");
                String n=sc.nextLine().trim();
                if(n.isEmpty()){
                    System.out.println("Name cannot be blank.");
                }
                else{
                    ClubPilotApp.displayNames.put(u, n);
                    DatabaseManager.saveUser(u, ClubPilotApp.users.get(u),
                        n, ClubPilotApp.emails.getOrDefault(u, ""), ClubPilotApp.getRole(u));
                    System.out.println("Updated.");
                }
            }
            else if(choice.equals("2")){
                System.out.print("New email: ");
                String e=sc.nextLine().trim().toLowerCase();
                if(e.isEmpty() || !e.contains("@") || !e.contains(".")){
                    System.out.println("Invalid email.");
                }
                else{
                    ClubPilotApp.emails.put(u, e);
                    DatabaseManager.saveUser(u, ClubPilotApp.users.get(u),
                        ClubPilotApp.displayNames.getOrDefault(u, u), e, ClubPilotApp.getRole(u));
                    System.out.println("Updated.");
                }
            }
            else if(choice.equals("3")){
                changePassword(sc, u);
            }
            else if(choice.equals("4")){
                showMyEvents(u);
            }
            else if(choice.equals("5")){
                showMyTasks(u);
            }
            else if(choice.equals("6")){
                showProfileCompletion(u);
            }
            else if(choice.equals("7")){
                showMyActivitySummary(u);
            }
            else if(choice.equals("8")){
                showMyUpcomingEvents(u);
            }
            else if(choice.equals("9")){
                showMyPendingTasks(u);
            }
            else if(choice.equals("10")){
                if(deleteMyAccount(sc, u)){
                    return;
                }
            }
            else if(choice.equals("11")){
                return;
            }
            else{
                System.out.println("Invalid choice.");
            }
        }
    }

    private static void changePassword(Scanner sc, String u){
        System.out.print("Current password: ");
        String oldPass=sc.nextLine().trim();
        if(!oldPass.equals(ClubPilotApp.users.get(u))){
            System.out.println("Incorrect current password.");
            return;
        }
        
        System.out.print("New password: ");
        String p1=sc.nextLine().trim();
        
        if(p1.isEmpty()){
            System.out.println("Password cannot be blank.");
            return;
        }
        
        if(p1.length() < 8 || !p1.startsWith("686")){
            System.out.println("Password must be at least 8 characters and start with '686'.");
            return;
        }
        
        System.out.print("Confirm new password: ");
        String p2=sc.nextLine().trim();
        
        if(!p1.equals(p2)){
            System.out.println("Passwords do not match.");
            return;
        }
        
        ClubPilotApp.users.put(u, p1);
        DatabaseManager.saveUser(u, p1,
            ClubPilotApp.displayNames.getOrDefault(u, u),
            ClubPilotApp.emails.getOrDefault(u, ""),
            ClubPilotApp.getRole(u));
        System.out.println("Password changed.");
    }

    private static void showMyEvents(String u){
        System.out.println("\n--- My Events ---");
        CentralBackend.events = DatabaseManager.loadEvents();
        boolean isManager=ClubPilotApp.isManager();
        if(isManager){
            System.out.println("Managed Events(All Events):");
            boolean any=false;
            for(Event e : CentralBackend.events){
                System.out.println("  [" + e.getId() + "] " + e.getTitle() + " (" + e.getStatus() + ") on " + e.getDate());
                any=true;
            }
            if(!any){
                System.out.println("  (none)");
            }
        }
        else{
            System.out.println("Joined:");
            boolean any=false;
            for(Event e:CentralBackend.events){
                if(e.joined.contains(u)){
                    System.out.println("  [" + e.getId() + "] " + e.getTitle() + " (" + e.getStatus() + ") on " + e.getDate());
                    any=true;
                }
            }
            if(!any){
                System.out.println("  (none)");
            }
        }
        System.out.println("Attended(approved):");
        boolean anyAtt=false;
        for(Event e : CentralBackend.events){
            if(e.attended.contains(u)){
                System.out.println("  [" + e.getId() + "] " + e.getTitle());
                anyAtt=true;
            }
        }
        if(!anyAtt){
            System.out.println("  (none)");
        }
        System.out.println("Attendance pending:");
        boolean anyPend=false;
        for(Event e : CentralBackend.events){
            if(e.pending.contains(u)){
                System.out.println("  [" + e.getId() + "] " + e.getTitle());
                anyPend=true;
            }
        }
        if(!anyPend){
            System.out.println("  (none)");
        }
    }

    private static void showMyTasks(String u){
        System.out.println("\n--- My Tasks ---");
        boolean any=false;
        for(Task t : TaskManagementApp.taskRepo.findAll().values()){
            if(u.equalsIgnoreCase(t.getAssignedTo())){
                System.out.println("  [" + t.getTaskId() + "] " + t.getTitle() + " | " + t.getStatus() + " | priority " + t.getPriority() + " | due " + t.getDeadline());
                any=true;
            }
        }
        
        if(!any){
            System.out.println("  (none)");
        }
    }

    private static void showProfileCompletion(String u){
        System.out.println("\n===== PROFILE COMPLETION =====");

        String name = ClubPilotApp.displayNames.getOrDefault(u, "");
        String email = ClubPilotApp.emails.getOrDefault(u, "");

        boolean nameSet = !name.isEmpty() && !name.equals(u);
        boolean emailSet = !email.isEmpty() && email.contains("@");
        boolean passSet = ClubPilotApp.users.get(u) != null && !ClubPilotApp.users.get(u).isEmpty();

        CentralBackend.events = DatabaseManager.loadEvents();
        boolean anyJoin = false;
        for(Event e : CentralBackend.events){
            if(e.joined.contains(u)){ anyJoin = true; break; }
        }

        boolean anyTaskDone = false;
        for(Task t : TaskManagementApp.taskRepo.findAll().values()){
            if(u.equalsIgnoreCase(t.getAssignedTo()) && t.getStatus() == TaskStatus.COMPLETED){
                anyTaskDone = true; break;
            }
        }

        int total = 5;
        int done = 0;
        if(nameSet) done++;
        if(emailSet) done++;
        if(passSet) done++;
        if(anyJoin) done++;
        if(anyTaskDone) done++;

        int percent = (done * 100) / total;
        int filled = done * 2;

        StringBuilder bar = new StringBuilder("[");
        for(int i = 0; i < 10; i++){
            if(i < filled) bar.append("█");
            else bar.append("░");
        }
        bar.append("] ").append(percent).append("%");

        System.out.println(bar);

        System.out.println((nameSet ? "✔" : "✘") + " Display name set");
        System.out.println((emailSet ? "✔" : "✘") + " Email set");
        System.out.println((passSet ? "✔" : "✘") + " Password set");
        System.out.println((anyJoin ? "✔" : "✘") + " Joined at least one event");
        System.out.println((anyTaskDone ? "✔" : "✘") + " Completed at least one task");
    }

    private static void showMyActivitySummary(String u){
        System.out.println("\n===== MY ACTIVITY SUMMARY =====");

        CentralBackend.events = DatabaseManager.loadEvents();

        int joined = 0;
        int attended = 0;
        int pendingAtt = 0;

        for(Event e : CentralBackend.events){
            if(e.joined.contains(u)) joined++;
            if(e.attended.contains(u)) attended++;
            if(e.pending.contains(u)) pendingAtt++;
        }

        int assigned = 0;
        int completed = 0;

        for(Task t : TaskManagementApp.taskRepo.findAll().values()){
            if(u.equalsIgnoreCase(t.getAssignedTo())){
                assigned++;
                if(t.getStatus() == TaskStatus.COMPLETED) completed++;
            }
        }

        int points = joined + (attended * 2) + (completed * 3);

        System.out.println("Events Joined      : " + joined);
        System.out.println("Events Attended    : " + attended);
        System.out.println("Attendance Pending : " + pendingAtt);
        System.out.println("Tasks Assigned     : " + assigned);
        System.out.println("Tasks Completed    : " + completed);
        System.out.println("-----------------------------");
        System.out.println("Contribution Points: " + points);
    }

    private static void showMyUpcomingEvents(String u){
        System.out.println("\n===== MY UPCOMING EVENTS =====");
        CentralBackend.events = DatabaseManager.loadEvents();

        boolean any = false;
        for(Event e : CentralBackend.events){
            if(e.joined.contains(u)
                    && (e.getStatus() == EventStatus.UPCOMING || e.getStatus() == EventStatus.ONGOING)){
                System.out.println("  [" + e.getId() + "] " + e.getTitle()
                    + " on " + e.getDate()
                    + " (" + e.getStartTime() + "-" + e.getEndTime() + ")"
                    + " [" + e.getStatus() + "]");
                any = true;
            }
        }

        if(!any){
            System.out.println("  (none)");
        }
    }

    private static void showMyPendingTasks(String u){
        System.out.println("\n===== MY PENDING TASKS =====");
        boolean any = false;

        for(Task t : TaskManagementApp.taskRepo.findAll().values()){
            if(u.equalsIgnoreCase(t.getAssignedTo()) && t.getStatus() != TaskStatus.COMPLETED){
                System.out.println("  [" + t.getTaskId() + "] " + t.getTitle()
                    + " | " + t.getPriority()
                    + " | due " + t.getDeadline()
                    + " | " + t.getStatus());
                any = true;
            }
        }

        if(!any){
            System.out.println("  (none)");
        }
    }

    private static boolean deleteMyAccount(Scanner sc, String u){
        System.out.println("\nWARNING: This will permanently delete your account.");
        System.out.print("Type 'DELETE' to confirm: ");
        String confirm = sc.nextLine().trim();

        if(!confirm.equals("DELETE")){
            System.out.println("Cancelled.");
            return false;
        }

        if("admin".equals(ClubPilotApp.getRole(u))){
            int adminCount = 0;
            for(String r : ClubPilotApp.roles.values()){
                if("admin".equals(r)) adminCount++;
            }
            if(adminCount <= 1){
                System.out.println("Cannot delete: you are the only admin.");
                return false;
            }
        }

        ClubPilotApp.users.remove(u);
        ClubPilotApp.displayNames.remove(u);
        ClubPilotApp.emails.remove(u);
        ClubPilotApp.roles.remove(u);

        DatabaseManager.deleteUser(u);

        System.out.println("Account deleted. Logging out...");
        ClubPilotApp.currentUser = null;

        if(!ClubPilotApp.login()){
            return true;
        }
        return true;
    }
}