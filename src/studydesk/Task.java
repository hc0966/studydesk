package studydesk;

/**
 * 一条学习任务。
 * 这个类只负责保存数据，具体的数据库操作放在 TaskStore 中。
 */
public class Task {

    private int id;
    private String title;
    private String category;
    private String priority;
    private String dueDate;
    private boolean done;

    public Task(int id, String title, String category, String priority,
                String dueDate, boolean done) {
        this.id = id;
        this.title = title;
        this.category = category;
        this.priority = priority;
        this.dueDate = dueDate;
        this.done = done;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getCategory() {
        return category;
    }

    public void setCategory(String category) {
        this.category = category;
    }

    public String getPriority() {
        return priority;
    }

    public void setPriority(String priority) {
        this.priority = priority;
    }

    public String getDueDate() {
        return dueDate;
    }

    public void setDueDate(String dueDate) {
        this.dueDate = dueDate;
    }

    public boolean isDone() {
        return done;
    }

    public void setDone(boolean done) {
        this.done = done;
    }

    public String getStatus() {
        if (done) {
            return "已完成";
        }
        return "待完成";
    }

    @Override
    public String toString() {
        return title;
    }
}
