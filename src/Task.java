//task: one row from the database
public class Task {

    //set once, never change
    private final int id;
    private final String title;
    private final String status;
    private final String createdAt;

    //build task
    public Task(int id, String title, String status, String createdAt) {
        this.id = id;
        this.title = title;
        this.status = status;
        this.createdAt = createdAt;
    }

    public int getId() {
        return id;
    }

    public String getTitle() {
        return title;
    }

    public String getStatus() {
        return status;
    }

    public String getCreatedAt() {
        return createdAt;
    }
}
