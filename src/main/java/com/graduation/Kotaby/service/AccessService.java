package com.graduation.Kotaby.service;

import com.graduation.Kotaby.entity.primary.Task;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

@Service("accessService")
public class AccessService {

    private final TaskService taskService;

    public AccessService(TaskService taskService) {
        this.taskService = taskService;
    }

    public boolean isCurrentUser(long userId) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        return authentication != null && authentication.getName().equals(String.valueOf(userId));
    }

    public boolean ownsTask(int taskId) {
        Task task = taskService.getTask(taskId);
        return task != null && isCurrentUser(task.getUser().getId());
    }
}
