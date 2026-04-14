package com.taskflow.taskservice.service;

import com.taskflow.taskservice.dto.AddTagRequest;
import com.taskflow.taskservice.dto.CommentResponse;
import com.taskflow.taskservice.dto.CreateCommentRequest;
import com.taskflow.taskservice.dto.CreateTaskRequest;
import com.taskflow.taskservice.dto.TaskResponse;
import com.taskflow.taskservice.dto.UpdateTaskStatusRequest;
import com.taskflow.taskservice.entity.Comment;
import com.taskflow.taskservice.entity.Tag;
import com.taskflow.taskservice.entity.Task;
import com.taskflow.taskservice.exception.CommentNotFoundException;
import com.taskflow.taskservice.exception.TaskNotFoundException;
import com.taskflow.taskservice.exception.TagNotFoundException;
import com.taskflow.taskservice.exception.UserNotFoundException;
import com.taskflow.taskservice.repository.CommentRepository;
import com.taskflow.taskservice.repository.TagRepository;
import com.taskflow.taskservice.repository.TaskRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class TaskService {
    private final TaskRepository taskRepository;
    private final CommentRepository commentRepository;
    private final TagRepository tagRepository;
    private final UserServiceClient userServiceClient;


    public TaskService(
            TaskRepository taskRepository,
            CommentRepository commentRepository,
            TagRepository tagRepository,
            UserServiceClient userServiceClient
    ) {
        this.taskRepository = taskRepository;
        this.commentRepository = commentRepository;
        this.tagRepository = tagRepository;
        this.userServiceClient = userServiceClient;
    }

    private TaskResponse mapToTaskResponse(Task task) {
        return new TaskResponse(
                task.getId(),
                task.getTitle(),
                task.getDescription(),
                task.getStatus(),
                task.getUserId(),
                task.getCreatedAt(),
                task.getComments()
                        .stream()
                        .map(comment -> new CommentResponse(
                                comment.getId(),
                                comment.getContent(),
                                comment.getCreatedAt()
                        ))
                        .toList(),
                task.getTags()
                        .stream()
                        .map(Tag::getName)
                        .sorted()
                        .toList()
        );
    }

    public TaskResponse createTask(CreateTaskRequest request) {
        if (!userServiceClient.userExists(request.userId())) {
            throw new UserNotFoundException("User not found with id: " + request.userId());
        }

        Task newTask = new Task(request.title(), request.description(), request.userId());

        Task savedTask = taskRepository.save(newTask);

        return mapToTaskResponse(savedTask);

    }

    public List<TaskResponse> getAllTasks() {
        return taskRepository
                .findAll()
                .stream()
                .map(this::mapToTaskResponse)
                .toList();
    }

    public List<TaskResponse> getTasksByUserId(Long userId) {
        return taskRepository
                .findByUserId(userId)
                .stream()
                .map(this::mapToTaskResponse)
                .toList();
    }

    public TaskResponse updateTaskStatus(Long id, UpdateTaskStatusRequest request) {
        Task task = taskRepository.findById(id)
                .orElseThrow(() -> new TaskNotFoundException("Task not found with id: " + id));

        task.setStatus(request.status());

        Task savedTask = taskRepository.save(task);

        return mapToTaskResponse(savedTask);
    }

    public TaskResponse getTaskById(Long id) {
        Task task = taskRepository.findById(id)
                .orElseThrow(() -> new TaskNotFoundException("Task not found with id: " + id));

        return mapToTaskResponse(task);
    }

    public TaskResponse addCommentToTask(Long taskId, CreateCommentRequest request) {
        Task task = taskRepository.findById(taskId)
                .orElseThrow(() -> new TaskNotFoundException("Task not found with id: " + taskId));

        Comment comment = new Comment(request.content(), task);
        task.addComment(comment);
        commentRepository.save(comment);

        return mapToTaskResponse(task);
    }

    public TaskResponse addTagToTask(Long taskId, AddTagRequest request) {
        Task task = taskRepository.findById(taskId)
                .orElseThrow(() -> new TaskNotFoundException("Task not found with id: " + taskId));

        Tag tag = tagRepository.findByName(request.name())
                .orElseGet(() -> tagRepository.save(new Tag(request.name())));

        task.addTag(tag);
        taskRepository.save(task);

        return mapToTaskResponse(task);
    }

    public TaskResponse deleteCommentFromTask(Long taskId, Long commentId) {
        Task task = taskRepository.findById(taskId)
                .orElseThrow(() -> new TaskNotFoundException("Task not found with id: " + taskId));

        Comment comment = task.getComments()
                .stream()
                .filter(existingComment -> existingComment.getId().equals(commentId))
                .findFirst()
                .orElseThrow(() -> new CommentNotFoundException("Comment not found with id: " + commentId));

        task.removeComment(comment);
        commentRepository.delete(comment);

        return mapToTaskResponse(task);
    }

    public TaskResponse removeTagFromTask(Long taskId, Long tagId) {
        Task task = taskRepository.findById(taskId)
                .orElseThrow(() -> new TaskNotFoundException("Task not found with id: " + taskId));

        Tag tag = task.getTags()
                .stream()
                .filter(existingTag -> existingTag.getId().equals(tagId))
                .findFirst()
                .orElseThrow(() -> new TagNotFoundException("Tag not found with id: " + tagId));

        task.removeTag(tag);
        taskRepository.save(task);

        return mapToTaskResponse(task);
    }
}
