public class Task {
    private Integer id;
    private String title;
    private String description;
    private boolean completed;
    private String category;
    private String createdDate;

    public Task(Integer id, String title, String description, boolean completed, String category, String createdDate) {
        this.id = id;
        this.title = title;
        this.description = description;
        this.completed = completed;
        this.category = category != null ? category : "General";
        this.createdDate = createdDate;
    }

    public Task(String title, String description, String category) {
        this(null, title, description, false, category, null);
    }

    public Task(String title, String description) {
        this(null, title, description, false, "General", null);
    }

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public boolean isCompleted() {
        return completed;
    }

    public void setCompleted(boolean completed) {
        this.completed = completed;
    }

    public String getCategory() {
        return category;
    }

    public void setCategory(String category) {
        this.category = category != null ? category : "General";
    }

    public String getCreatedDate() {
        return createdDate;
    }

    public void setCreatedDate(String createdDate) {
        this.createdDate = createdDate;
    }
}

