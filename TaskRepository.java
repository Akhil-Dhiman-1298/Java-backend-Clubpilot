import java.util.HashMap;
import java.util.Map;

public class TaskRepository{
    private Map<Integer, Task> tasks=new HashMap<>();
    private int nextTaskId = 1;
    public TaskRepository() {
        for (Task t : DatabaseManager.loadTasks()) {
            tasks.put(t.getTaskId(), t);
            if (t.getTaskId() >= nextTaskId) {
                nextTaskId = t.getTaskId() + 1;
            }
        }
    }

    public int nextId() {  
        return nextTaskId++;
    }

    public void add(Task task) {
        if (tasks.containsKey(task.getTaskId())) {
            System.out.println("Task ID already exists!");
            return;
        }
        tasks.put(task.getTaskId(), task);
        DatabaseManager.saveTask(task);
        System.out.println("Task added successfully.");
    }

    public Task findById(int taskId) {
        return tasks.get(taskId);
    }

    public Map<Integer, Task> findAll() {
        return tasks;
    }

    public void delete(int taskId){
        tasks.remove(taskId);
        DatabaseManager.deleteTask(taskId);
    }

    public boolean exists(int taskId) {
        return tasks.containsKey(taskId);
    }

    public void update(Task task) {
        if (tasks.containsKey(task.getTaskId())) {
            tasks.put(task.getTaskId(), task);
            DatabaseManager.saveTask(task);
        }
    }
}