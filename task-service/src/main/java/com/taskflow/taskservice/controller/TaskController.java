package com.taskflow.taskservice.controller;

import com.taskflow.taskservice.dto.AddTagRequest;
import com.taskflow.taskservice.dto.CreateCommentRequest;
import com.taskflow.taskservice.dto.CreateTaskRequest;
import com.taskflow.taskservice.dto.TaskResponse;
import com.taskflow.taskservice.dto.UpdateTaskStatusRequest;
import com.taskflow.taskservice.service.TaskService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/tasks")
public class TaskController {

    private final TaskService taskService;


    public TaskController(TaskService taskService) {
        this.taskService = taskService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public TaskResponse createTask(@Valid @RequestBody CreateTaskRequest request) {
        return taskService.createTask(request);
    }

    @GetMapping
    public List<TaskResponse> getAllTasks() {
        return taskService.getAllTasks();
    }

    @GetMapping("/user/{userId}")
    public List<TaskResponse> getTasksByUserId(@PathVariable Long userId) {
        return taskService.getTasksByUserId(userId);
    }

    @GetMapping("/{id}")
    public TaskResponse getTaskById(@PathVariable Long id) {
        return taskService.getTaskById(id);
    }

    @PostMapping("/{id}/comments")
    @ResponseStatus(HttpStatus.CREATED)
    public TaskResponse addCommentToTask(
            @PathVariable Long id,
            @Valid @RequestBody CreateCommentRequest request
    ) {
        return taskService.addCommentToTask(id, request);
    }

    @PostMapping("/{id}/tags")
    @ResponseStatus(HttpStatus.CREATED)
    public TaskResponse addTagToTask(
            @PathVariable Long id,
            @Valid @RequestBody AddTagRequest request
    ) {
        return taskService.addTagToTask(id, request);
    }

    @DeleteMapping("/{taskId}/comments/{commentId}")
    public TaskResponse deleteCommentFromTask(
            @PathVariable Long taskId,
            @PathVariable Long commentId
    ) {
        return taskService.deleteCommentFromTask(taskId, commentId);
    }

    @DeleteMapping("/{taskId}/tags/{tagId}")
    public TaskResponse removeTagFromTask(
            @PathVariable Long taskId,
            @PathVariable Long tagId
    ) {
        return taskService.removeTagFromTask(taskId, tagId);
    }

    @PutMapping("/{id}/status")
    public TaskResponse updateTaskStatus(
            @PathVariable Long id,
            @Valid @RequestBody UpdateTaskStatusRequest updateTaskStatusRequest
    ) {
        return taskService.updateTaskStatus(id, updateTaskStatusRequest);
    }
}
