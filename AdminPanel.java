import java.util.*;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class AdminPanel {

    private static ArrayList<String> activityLog = new ArrayList<>();

    public static void show(Scanner sc) {
        while (true) {
            System.out.println("\n===== ADMIN PANEL =====");
            System.out.println("1. Manage Member Roles");
            System.out.println("2. View Activity Log");
            System.out.println("3. System Stats");
            System.out.println("4. Top Contributors");
            System.out.println("5. Event Health Report");
            System.out.println("6. Inactive Members Report");
            System.out.println("7. Activity Summary");
            System.out.println("8. Recent Joins");
            System.out.println("9. Top Rated Events");
            System.out.println("10. Back to Main Menu");

            System.out.print("Enter your choice: ");
            String choice = sc.nextLine().trim();

            switch (choice) {
                case "1": manageMemberRoles(sc); break;
                case "2": viewActivityLog(); break;
                case "3": viewSystemStats(); break;
                case "4": viewTopContributors(); break;
                case "5": viewEventHealth(); break;
                case "6": viewInactiveMembers(); break;
                case "7": viewActivitySummary(); break;
                case "8": viewRecentJoins(); break;
                case "9": viewTopRatedEvents(); break;
                case "10": return;
                default: System.out.println("Invalid choice. Try again.");
            }
        }
    }

    private static void manageMemberRoles(Scanner sc) {

        System.out.print("\nEnter member username: ");
        String username = sc.nextLine().trim();

        if (!ClubPilotApp.users.containsKey(username)) {
            System.out.println("Member not found.");
            return;
        }

        if (username.equals(ClubPilotApp.currentUser)) {
            System.out.println("You cannot change your own role.");
            return;
        }

        System.out.println("Current Role: " + ClubPilotApp.roles.get(username));

        System.out.println("\nAvailable Roles:");
        System.out.println("1. Admin");
        System.out.println("2. Lead");
        System.out.println("3. Member");

        System.out.print("Select new role: ");
        String choice = sc.nextLine().trim();

        String newRole;

        switch (choice) {
            case "1": newRole = "admin"; break;
            case "2": newRole = "lead"; break;
            case "3": newRole = "member"; break;
            default:
                System.out.println("Invalid role choice.");
                return;
        }

        String oldRole = ClubPilotApp.roles.get(username);

        if (newRole.equals(oldRole)) {
            System.out.println("Member already has this role.");
            return;
        }

        DatabaseManager.updateUserRole(username, newRole);
        ClubPilotApp.roles.put(username, newRole);

        System.out.println("Member role updated successfully!");

        addActivity("Changed role of " + username +
            " from " + oldRole + " to " + newRole);
    }

    private static void viewActivityLog() {

        System.out.println("\n===== ADMIN ACTIVITY LOG =====");

        if (activityLog.isEmpty()) {
            System.out.println("No activities recorded yet.");
            return;
        }

        for (String activity : activityLog) {
            System.out.println(activity);
        }
    }

    private static void viewSystemStats() {

        System.out.println("\n===== SYSTEM STATS =====");

        CentralBackend.events = DatabaseManager.loadEvents();
        List<Task> allTasks = DatabaseManager.loadTasks();

        int totalMembers = ClubPilotApp.users.size();
        int totalEvents = CentralBackend.events.size();
        int totalTasks = allTasks.size();

        int totalJoined = 0;
        int totalAttended = 0;
        int totalPending = 0;

        for (Event e : CentralBackend.events) {
            totalJoined += e.joined.size();
            totalAttended += e.attended.size();
            totalPending += e.pending.size();
        }

        int completedTasks = 0;
        int pendingTasks = 0;
        int inProgressTasks = 0;

        for (Task t : allTasks) {
            if (t.getStatus() == TaskStatus.COMPLETED) {
                completedTasks++;
            } else if (t.getStatus() == TaskStatus.PENDING) {
                pendingTasks++;
            } else if (t.getStatus() == TaskStatus.IN_PROGRESS) {
                inProgressTasks++;
            }
        }

        System.out.println("========== MEMBERS ==========");
        System.out.println("Total Members       : " + totalMembers);

        System.out.println("\n========== EVENTS ==========");
        System.out.println("Total Events        : " + totalEvents);
        System.out.println("Event Joins         : " + totalJoined);
        System.out.println("Event Attendances   : " + totalAttended);
        System.out.println("Attendance Pending  : " + totalPending);

        System.out.println("\n========== TASKS ==========");
        System.out.println("Total Tasks         : " + totalTasks);
        System.out.println("Tasks Pending       : " + pendingTasks);
        System.out.println("Tasks In Progress   : " + inProgressTasks);
        System.out.println("Tasks Completed     : " + completedTasks);

        System.out.println("\n========== ADMIN ==========");
        System.out.println("Admin Actions       : " + activityLog.size());

        System.out.println("\n========== HIGHLIGHTS ==========");

        Event mostPopular = null;
        Event mostParticipated = null;
        String mostActiveUser = null;
        int maxActivePoints = 0;

        for (Event e : CentralBackend.events) {
            if (mostPopular == null || e.attended.size() > mostPopular.attended.size()) {
                mostPopular = e;
            }
            if (mostParticipated == null || e.joined.size() > mostParticipated.joined.size()) {
                mostParticipated = e;
            }
        }

        if (mostPopular != null && !mostPopular.attended.isEmpty()) {
            System.out.println("Most Popular Event  : " + mostPopular.getTitle() +
                " (" + mostPopular.attended.size() + " attended)");
        } else {
            System.out.println("Most Popular Event  : (none yet)");
        }

        if (mostParticipated != null && !mostParticipated.joined.isEmpty()) {
            System.out.println("Most Participated   : " + mostParticipated.getTitle() +
                " (" + mostParticipated.joined.size() + " joined)");
        } else {
            System.out.println("Most Participated   : (none yet)");
        }

        Map<String, Integer> activityPoints = new HashMap<>();

        for (Event e : CentralBackend.events) {
            for (String user : e.joined) {
                activityPoints.put(user, activityPoints.getOrDefault(user, 0) + 1);
            }
            for (String user : e.attended) {
                activityPoints.put(user, activityPoints.getOrDefault(user, 0) + 2);
            }
        }

        for (Task t : allTasks) {
            if (t.getStatus() == TaskStatus.COMPLETED) {
                String assignee = t.getAssignedTo();
                if (assignee != null) {
                    activityPoints.put(assignee, activityPoints.getOrDefault(assignee, 0) + 3);
                }
            }
        }

        for (Map.Entry<String, Integer> entry : activityPoints.entrySet()) {
            if (entry.getValue() > maxActivePoints) {
                maxActivePoints = entry.getValue();
                mostActiveUser = entry.getKey();
            }
        }

        if (mostActiveUser != null && maxActivePoints > 0) {
            System.out.println("Most Active User    : " + mostActiveUser +
                " (" + maxActivePoints + " points)");
        } else {
            System.out.println("Most Active User    : (none yet)");
        }

        addActivity("Viewed system stats");
    }

    private static void viewTopContributors() {

        System.out.println("\n===== TOP CONTRIBUTORS =====");

        CentralBackend.events = DatabaseManager.loadEvents();
        List<Task> allTasks = DatabaseManager.loadTasks();

        Map<String, Integer> points = new HashMap<>();

        for (String username : ClubPilotApp.users.keySet()) {
            points.put(username, 0);
        }

        for (Event e : CentralBackend.events) {
            for (String user : e.joined) {
                points.put(user, points.getOrDefault(user, 0) + 1);
            }
            for (String user : e.attended) {
                points.put(user, points.getOrDefault(user, 0) + 2);
            }
        }

        for (Task t : allTasks) {
            if (t.getStatus() == TaskStatus.COMPLETED) {
                String assignee = t.getAssignedTo();
                if (assignee != null && points.containsKey(assignee)) {
                    points.put(assignee, points.get(assignee) + 3);
                }
            }
        }

        List<Map.Entry<String, Integer>> list = new ArrayList<>(points.entrySet());
        list.sort((a, b) -> b.getValue() - a.getValue());

        boolean any = false;
        int rank = 1;

        for (Map.Entry<String, Integer> entry : list) {
            if (entry.getValue() > 0) {
                System.out.println(rank + ". " + entry.getKey() + " - " + entry.getValue() + " points");
                rank++;
                any = true;
            }
        }

        if (!any) {
            System.out.println("No contributions yet.");
        } else {
            System.out.println("\n(Points: joined=1, attended=2, task completed=3)");
        }

        addActivity("Viewed top contributors");
    }

    private static void viewEventHealth() {

        System.out.println("\n===== EVENT HEALTH REPORT =====");

        CentralBackend.events = DatabaseManager.loadEvents();

        if (CentralBackend.events.isEmpty()) {
            System.out.println("No events found.");
            return;
        }

        System.out.printf("%-4s %-28s %-10s %-10s %-6s %s%n",
            "ID", "Title", "Status", "Seats", "Fill", "Flag");

        System.out.println("-----------------------------------------------------------------------");

        for (Event e : CentralBackend.events) {

            int participants = e.getParticipants();
            int capacity = e.getCapacity();

            int fillPercent = 0;
            if (capacity > 0) {
                fillPercent = (participants * 100) / capacity;
            }

            String seats = participants + "/" + capacity;
            String fill = fillPercent + "%";

            String flag = "";

            if (e.getStatus() == EventStatus.CANCELLED && participants > 0) {
                flag = "⚠ cancelled but has joins";
            } else if (fillPercent < 20 && e.getStatus() != EventStatus.CANCELLED) {
                flag = "⚠ low participation";
            } else if (fillPercent >= 90 && e.getStatus() != EventStatus.CANCELLED) {
                flag = "✓ nearly full";
            }

            System.out.printf("%-4d %-28s %-10s %-10s %-6s %s%n",
                e.getId(),
                e.getTitle(),
                e.getStatus(),
                seats,
                fill,
                flag);
        }

        System.out.println("-----------------------------------------------------------------------");

        addActivity("Viewed event health report");
    }

    private static void viewInactiveMembers() {

        System.out.println("\n===== INACTIVE MEMBERS REPORT =====");

        CentralBackend.events = DatabaseManager.loadEvents();
        List<Task> allTasks = DatabaseManager.loadTasks();

        System.out.printf("%-12s %-10s %-8s %-10s %s%n",
            "Username", "Role", "Joined", "Attended", "Tasks Done");
        System.out.println("---------------------------------------------------");

        boolean any = false;

        for (String username : ClubPilotApp.users.keySet()) {

            int joined = 0;
            int attended = 0;

            for (Event e : CentralBackend.events) {
                if (e.joined.contains(username)) joined++;
                if (e.attended.contains(username)) attended++;
            }

            int tasksDone = 0;
            for (Task t : allTasks) {
                if (t.getStatus() == TaskStatus.COMPLETED
                        && t.getAssignedTo() != null
                        && t.getAssignedTo().equalsIgnoreCase(username)) {
                    tasksDone++;
                }
            }

            if (joined == 0 && attended == 0 && tasksDone == 0) {
                System.out.printf("%-12s %-10s %-8d %-10d %d%n",
                    username,
                    ClubPilotApp.getRole(username),
                    joined,
                    attended,
                    tasksDone);
                any = true;
            }
        }

        if (!any) {
            System.out.println("  (none — all members are active)");
        }

        System.out.println("---------------------------------------------------");

        addActivity("Viewed inactive members report");
    }

    private static void viewActivitySummary() {

        System.out.println("\n===== ACTIVITY SUMMARY =====");

        int roleChanges = 0;
        int searches = 0;
        int statsViews = 0;
        int healthViews = 0;
        int topViews = 0;
        int inactiveViews = 0;
        int recentViews = 0;
        int ratedViews = 0;

        for (String entry : activityLog) {
            if (entry.contains("Changed role")) roleChanges++;
            if (entry.contains("Searched for member")) searches++;
            if (entry.contains("Viewed system stats")) statsViews++;
            if (entry.contains("Viewed event health")) healthViews++;
            if (entry.contains("Viewed top contributors")) topViews++;
            if (entry.contains("Viewed inactive members")) inactiveViews++;
            if (entry.contains("Viewed recent joins")) recentViews++;
            if (entry.contains("Viewed top rated events")) ratedViews++;
        }

        System.out.println("Total Admin Actions  : " + activityLog.size());
        System.out.println("------------------------------");
        System.out.println("Role Changes         : " + roleChanges);
        System.out.println("Member Searches      : " + searches);
        System.out.println("Stats Views          : " + statsViews);
        System.out.println("Event Health Views   : " + healthViews);
        System.out.println("Top Contributors     : " + topViews);
        System.out.println("Inactive Reports     : " + inactiveViews);
        System.out.println("Recent Joins Views   : " + recentViews);
        System.out.println("Top Rated Views      : " + ratedViews);

        addActivity("Viewed activity summary");
    }

    private static void viewRecentJoins() {

        System.out.println("\n===== RECENT JOINS (Last 5) =====");

        CentralBackend.events = DatabaseManager.loadEvents();

        List<String> joins = new ArrayList<>();

        for (Event e : CentralBackend.events) {
            for (String user : e.joined) {
                joins.add(user + "  ->  [" + e.getId() + "] " + e.getTitle());
            }
        }

        if (joins.isEmpty()) {
            System.out.println("No joins yet.");
        } else {
            int count = 0;
            for (int i = joins.size() - 1; i >= 0 && count < 5; i--) {
                System.out.println("  " + joins.get(i));
                count++;
            }
        }

        addActivity("Viewed recent joins");
    }

    private static void viewTopRatedEvents() {

        System.out.println("\n===== TOP RATED EVENTS =====");

        CentralBackend.events = DatabaseManager.loadEvents();

        List<Pair<Event, Double>> list = new ArrayList<>();

        for (Event e : CentralBackend.events) {
            if (e.getRatingCount() > 0) {
                list.add(new Pair<>(e, e.getAverageRating()));
            }
        }

        if (list.isEmpty()) {
            System.out.println("No ratings yet.");
            return;
        }

        list.sort((a, b) -> Double.compare(b.getValue(), a.getValue()));

        int rank = 1;
        for (Pair<Event, Double> p : list) {
            System.out.printf("%d. %-30s - %.1f/5 (from %d users)%n",
                rank, p.getKey().getTitle(), p.getValue(), p.getKey().getRatingCount());
            rank++;
        }

        System.out.println("\n(Generics used: Pair<Event, Double>)");

        addActivity("Viewed top rated events");
    }

    private static void addActivity(String action) {

        String time = LocalDateTime.now().format(
            DateTimeFormatter.ofPattern("dd-MM-yyyy HH:mm:ss")
        );

        activityLog.add(time + " - " + action);
    }
}