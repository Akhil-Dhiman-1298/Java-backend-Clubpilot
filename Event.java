import java.util.*;
import java.util.concurrent.locks.ReentrantLock;

abstract class Event implements Comparable<Event> {
    private int id;
    private String title;
    private String date;
    private String startTime;
    private String endTime;
    private EventStatus status;
    private String category;
    private int capacity;
    private int participants;
    private final ReentrantLock lock = new ReentrantLock();
    LinkedHashSet<String> joined = new LinkedHashSet<>();
    TreeSet<String> attended = new TreeSet<>();
    LinkedList<String> pending = new LinkedList<>();
    HashSet<String> rejected = new HashSet<>();
    Map<String, Integer> ratings = new HashMap<>();

    Event(int id, String title, String date, String startTime, String endTime, EventStatus status, String category, int capacity, int participants) {
        this.id = id;
        this.title = title;
        this.date = date;
        this.startTime = startTime;
        this.endTime = endTime;
        this.status = status;
        this.category = category;
        this.capacity = capacity;
        this.participants = participants;
    }

    public abstract String getCategory();

    public int getId() { return id; }
    public String getTitle() { return title; }
    public String getDate() { return date; }
    public String getStartTime() { return startTime; }
    public String getEndTime() { return endTime; }
    public EventStatus getStatus() { return status; }
    public int getCapacity() { return capacity; }
    public int getParticipants() { return participants; }
    public String needcategory() { return category; }

    public void setTitle(String title) { this.title = title; }
    public void setStatus(EventStatus status) { this.status = status; }
    public void setCapacity(int capacity) { this.capacity = capacity; }
    public void setDate(String date) { this.date = date; }
    public void setStartTime(String startTime) { this.startTime = startTime; }
    public void setEndTime(String endTime) { this.endTime = endTime; }

    boolean join(String user) {
        lock.lock();
        try {
            if (participants >= capacity) return false;
            if (joined.contains(user)) return false;
            joined.add(user);
            participants++;
            return true;
        } finally {
            lock.unlock();
        }
    }

    synchronized boolean cancel(String user) {
        if (!joined.contains(user)) return false;
        if (status == EventStatus.ONGOING) return false;
        joined.remove(user);
        participants--;
        return true;
    }

    synchronized boolean requestAttendance(String user) {
        if (status != EventStatus.ONGOING) return false;
        if (!joined.contains(user)) return false;
        if (pending.contains(user)) return false;
        pending.add(user);
        return true;
    }

    synchronized boolean approve(String user) {
        if (!pending.contains(user)) return false;
        pending.remove(user);
        attended.add(user);
        return true;
    }

    synchronized boolean reject(String user) {
        if (!pending.contains(user)) return false;
        pending.remove(user);
        rejected.add(user);
        return true;
    }

    synchronized boolean addRating(String user, int rating) {
        if (!attended.contains(user)) return false;
        if (rating < 1 || rating > 5) return false;
        ratings.put(user, rating);
        return true;
    }

    public double getAverageRating() {
        if (ratings.isEmpty()) return 0.0;
        int sum = 0;
        for (int r : ratings.values()) sum += r;
        return (double) sum / ratings.size();
    }

    public int getRatingCount() {
        return ratings.size();
    }

    public int compareTo(Event other) {
        return Integer.compare(this.id, other.id);
    }

    public void checkAndAutoUpdateStatus() {
        if (status == EventStatus.CANCELLED) return;
        try {
            String[] dateParts = date.split("-");
            String formattedDate = dateParts[0] + "-" + String.format("%02d", Integer.parseInt(dateParts[1])) + "-" + String.format("%02d", Integer.parseInt(dateParts[2]));
            java.time.LocalDateTime now = java.time.LocalDateTime.now();
            java.time.LocalDateTime start = java.time.LocalDateTime.parse(formattedDate + "T" + startTime);
            java.time.LocalDateTime end = java.time.LocalDateTime.parse(formattedDate + "T" + endTime);
            EventStatus oldStatus = this.status;
            if (now.isAfter(end)) {
                this.status = EventStatus.COMPLETED;
            } else if (now.isAfter(start) && now.isBefore(end)) {
                this.status = EventStatus.ONGOING;
            } else if (now.isBefore(start)) {
                this.status = EventStatus.UPCOMING;
            }
            if (oldStatus != this.status) {
                DatabaseManager.saveEvent(this);
            }
        } catch (Exception e) {
            System.out.println("Auto-Status Error for Event ID " + id + ": " + e.getMessage());
        }
    }

    void show() {
        StringBuilder sb = new StringBuilder();
        sb.append("ID       : ").append(id).append(" | ").append(title).append(" [").append(getCategory()).append("]\n");
        sb.append("Date     : ").append(date).append(" (").append(startTime).append(" - ").append(endTime).append(")\n");
        sb.append("Status   : ").append(status.name().toLowerCase()).append("\n");
        sb.append("Seats    : ").append(participants).append("/").append(capacity).append("\n");
        sb.append("Joined   : ").append(joined).append("\n");
        sb.append("Attended : ").append(attended).append("\n");
        sb.append("Pending  : ").append(pending).append("\n");
        sb.append("Rejected : ").append(rejected).append("\n");
        sb.append("Rating   : ").append(ratings.isEmpty() ? "(none)" :
            String.format("%.1f/5 (from %d users)", getAverageRating(), getRatingCount())).append("\n");
        System.out.println(sb);
    }

    void showForUser() {
        System.out.println("ID       : " + id + " | " + title + " [" + getCategory() + "]");
        System.out.println("Date     : " + date + " (" + startTime + " - " + endTime + ")");
        System.out.println("Status   : " + status.name().toLowerCase());
        System.out.println("Seats    : " + participants + "/" + capacity);
        if (!ratings.isEmpty()) {
            System.out.println("Rating   : " + String.format("%.1f/5", getAverageRating()));
        }
        System.out.println();
    }
}