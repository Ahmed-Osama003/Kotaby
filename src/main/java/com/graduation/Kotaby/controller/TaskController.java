package com.graduation.Kotaby.controller;

import com.graduation.Kotaby.DTO.TaskDTO;
import com.graduation.Kotaby.service.TaskService;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/tasks")
@CrossOrigin(origins = "*")
public class TaskController {

    @Autowired
    private TaskService taskService;

    @PreAuthorize("@accessService.isCurrentUser(#userId)")
    @PostMapping("/create-reading-plan")
    public ResponseEntity<List<TaskDTO>> createReadingPlan(
            @RequestParam int userId,
            @RequestParam @Min(value = 1, message = "The plan must be at least 1 day")
            @Max(value = 604, message = "The plan cannot be longer than 604 days") int days) {
        List<TaskDTO> tasks = taskService.createQuranReadingPlan(userId, days);
        return ResponseEntity.ok(tasks);
    }

    @PreAuthorize("@accessService.isCurrentUser(#userId)")
    @GetMapping("/user/{userId}")
    public ResponseEntity<List<TaskDTO>> getUserTasks(@PathVariable int userId) {
        List<TaskDTO> tasks = taskService.getUserTasksAsDTO(userId);
        return ResponseEntity.ok(tasks);
    }

    @PreAuthorize("@accessService.ownsTask(#taskId)")
    @PutMapping("/{taskId}/complete")
    public ResponseEntity<TaskDTO> completeTask(@PathVariable int taskId) {
        TaskDTO task = taskService.completeTask(taskId);
        return ResponseEntity.ok(task);
    }

    @PreAuthorize("@accessService.ownsTask(#taskId)")
    @PutMapping("/{taskId}/progress")
    public ResponseEntity<TaskDTO> updateTaskProgress(
            @PathVariable int taskId,
            @RequestParam @Min(value = 0, message = "Progress must be between 0 and 100")
            @Max(value = 100, message = "Progress must be between 0 and 100") int progress) {
        TaskDTO task = taskService.updateTaskProgress(taskId, progress);
        return ResponseEntity.ok(task);
    }

    @PreAuthorize("@accessService.isCurrentUser(#userId)")
    @DeleteMapping("/user/{userId}")
    public ResponseEntity<Void> deleteUserTasks(@PathVariable int userId) {
        taskService.deleteUserTasks(userId);
        return ResponseEntity.ok().build();
    }

    @PreAuthorize("@accessService.isCurrentUser(#userId)")
    @GetMapping("/user/{userId}/summary")
    public ResponseEntity<TaskSummary> getTaskSummary(@PathVariable int userId) {
        List<TaskDTO> tasks = taskService.getUserTasksAsDTO(userId);

        int totalTasks = tasks.size();
        int completedTasks = (int) tasks.stream().filter(TaskDTO::isCompleted).count();
        int totalPages = tasks.stream().mapToInt(t -> t.getEndPage() - t.getStartPage() + 1).sum();
        double completionPercentage = totalTasks > 0 ? (double) completedTasks / totalTasks * 100 : 0;

        TaskSummary summary = new TaskSummary(totalTasks, completedTasks,
                totalTasks - completedTasks, totalPages, completionPercentage);

        return ResponseEntity.ok(summary);
    }

    public static class TaskSummary {
        private int totalTasks;
        private int completedTasks;
        private int remainingTasks;
        private int totalPages;
        private double completionPercentage;

        public TaskSummary(int totalTasks, int completedTasks, int remainingTasks,
                           int totalPages, double completionPercentage) {
            this.totalTasks = totalTasks;
            this.completedTasks = completedTasks;
            this.remainingTasks = remainingTasks;
            this.totalPages = totalPages;
            this.completionPercentage = completionPercentage;
        }

        public int getTotalTasks() { return totalTasks; }
        public int getCompletedTasks() { return completedTasks; }
        public int getRemainingTasks() { return remainingTasks; }
        public int getTotalPages() { return totalPages; }
        public double getCompletionPercentage() { return completionPercentage; }

        public void setTotalTasks(int totalTasks) { this.totalTasks = totalTasks; }
        public void setCompletedTasks(int completedTasks) { this.completedTasks = completedTasks; }
        public void setRemainingTasks(int remainingTasks) { this.remainingTasks = remainingTasks; }
        public void setTotalPages(int totalPages) { this.totalPages = totalPages; }
        public void setCompletionPercentage(double completionPercentage) { this.completionPercentage = completionPercentage; }
    }
}
