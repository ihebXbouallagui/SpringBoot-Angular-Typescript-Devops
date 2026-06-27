package tn.esprit.portfolio.core.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import tn.esprit.portfolio.core.entity.TodoPriority;
import tn.esprit.portfolio.core.entity.TodoStatus;

import java.time.LocalDate;

public class TodoCreateDto {

    @NotBlank(message = "Le titre est obligatoire")
    private String title;

    private String description;

    @NotNull(message = "La priorité est obligatoire")
    private TodoPriority priority;

    private LocalDate dueDate;

    // Default to PENDING if not provided is handled in service or mapping
    private TodoStatus status;

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public TodoPriority getPriority() { return priority; }
    public void setPriority(TodoPriority priority) { this.priority = priority; }
    public LocalDate getDueDate() { return dueDate; }
    public void setDueDate(LocalDate dueDate) { this.dueDate = dueDate; }
    public TodoStatus getStatus() { return status; }
    public void setStatus(TodoStatus status) { this.status = status; }
}
