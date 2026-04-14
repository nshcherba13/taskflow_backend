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
import com.taskflow.taskservice.entity.TaskStatus;
import com.taskflow.taskservice.exception.TaskNotFoundException;
import com.taskflow.taskservice.exception.UserNotFoundException;
import com.taskflow.taskservice.repository.CommentRepository;
import com.taskflow.taskservice.repository.TagRepository;
import com.taskflow.taskservice.repository.TaskRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.lang.reflect.Field;
import java.util.List;
import java.util.Optional;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class TaskServiceTest {

    @Mock
    private TaskRepository taskRepository;

    @Mock
    private CommentRepository commentRepository;

    @Mock
    private TagRepository tagRepository;

    @Mock
    private UserServiceClient userServiceClient;

    @InjectMocks
    private TaskService taskService;

    @Test
    void shouldCreateTaskWithNewStatus() throws Exception {
        CreateTaskRequest request = new CreateTaskRequest(
                "Finish task-service",
                "Implement service logic",
                1L
        );

        Task savedTask = new Task(request.title(), request.description(), request.userId());
        setId(savedTask, 1L);

        when(userServiceClient.userExists(1L)).thenReturn(true);
        when(taskRepository.save(any(Task.class))).thenReturn(savedTask);

        TaskResponse response = taskService.createTask(request);

        assertEquals(1L, response.id());
        assertEquals("Finish task-service", response.title());
        assertEquals("Implement service logic", response.description());
        assertEquals(TaskStatus.NEW, response.status());
        assertEquals(1L, response.userId());
        assertTrue(response.createdAt() != null);
        assertTrue(response.comments().isEmpty());
        assertTrue(response.tags().isEmpty());
        verify(userServiceClient).userExists(1L);
    }

    @Test
    void shouldThrowWhenUserDoesNotExistDuringTaskCreation() {
        CreateTaskRequest request = new CreateTaskRequest(
                "Finish task-service",
                "Implement service logic",
                99L
        );

        when(userServiceClient.userExists(99L)).thenReturn(false);

        UserNotFoundException exception = assertThrows(
                UserNotFoundException.class,
                () -> taskService.createTask(request)
        );

        assertEquals("User not found with id: 99", exception.getMessage());
        verify(taskRepository, never()).save(any(Task.class));
    }

    @Test
    void shouldReturnTasksByUserId() throws Exception {
        Task firstTask = new Task("Task 1", "First", 5L);
        Task secondTask = new Task("Task 2", "Second", 5L);
        setId(firstTask, 1L);
        setId(secondTask, 2L);

        when(taskRepository.findByUserId(5L)).thenReturn(List.of(firstTask, secondTask));

        List<TaskResponse> tasks = taskService.getTasksByUserId(5L);

        assertEquals(2, tasks.size());
        assertEquals(5L, tasks.getFirst().userId());
        assertEquals(5L, tasks.get(1).userId());
    }

    @Test
    void shouldUpdateTaskStatus() throws Exception {
        Task task = new Task("Task", "Description", 7L);
        setId(task, 10L);

        when(taskRepository.findById(10L)).thenReturn(Optional.of(task));
        when(taskRepository.save(task)).thenReturn(task);

        TaskResponse response = taskService.updateTaskStatus(
                10L,
                new UpdateTaskStatusRequest(TaskStatus.DONE)
        );

        assertEquals(TaskStatus.DONE, response.status());
        verify(taskRepository).save(task);
    }

    @Test
    void shouldThrowWhenTaskIsNotFound() {
        when(taskRepository.findById(99L)).thenReturn(Optional.empty());

        TaskNotFoundException exception = assertThrows(
                TaskNotFoundException.class,
                () -> taskService.updateTaskStatus(99L, new UpdateTaskStatusRequest(TaskStatus.DONE))
        );

        assertEquals("Task not found with id: 99", exception.getMessage());
    }

    @Test
    void shouldAddCommentToTask() throws Exception {
        Task task = new Task("Task", "Description", 7L);
        setId(task, 10L);

        when(taskRepository.findById(10L)).thenReturn(Optional.of(task));
        when(commentRepository.save(any(Comment.class))).thenAnswer(invocation -> {
            Comment comment = invocation.getArgument(0);
            setId(comment, 100L, Comment.class);
            return comment;
        });

        TaskResponse response = taskService.addCommentToTask(10L, new CreateCommentRequest("First comment"));

        assertEquals(1, response.comments().size());
        CommentResponse commentResponse = response.comments().getFirst();
        assertEquals(100L, commentResponse.id());
        assertEquals("First comment", commentResponse.content());
        verify(commentRepository).save(any(Comment.class));
    }

    @Test
    void shouldAddNewTagToTask() throws Exception {
        Task task = new Task("Task", "Description", 7L);
        setId(task, 10L);
        Tag backendTag = new Tag("backend");
        setId(backendTag, 200L, Tag.class);

        when(taskRepository.findById(10L)).thenReturn(Optional.of(task));
        when(tagRepository.findByName("backend")).thenReturn(Optional.empty());
        when(tagRepository.save(any(Tag.class))).thenReturn(backendTag);
        when(taskRepository.save(task)).thenReturn(task);

        TaskResponse response = taskService.addTagToTask(10L, new AddTagRequest("backend"));

        assertEquals(List.of("backend"), response.tags());
        assertEquals(Set.of(task), backendTag.getTasks());
        verify(tagRepository).save(any(Tag.class));
        verify(taskRepository).save(task);
    }

    @Test
    void shouldReuseExistingTagByName() throws Exception {
        Task task = new Task("Task", "Description", 7L);
        setId(task, 10L);
        Tag existingTag = new Tag("backend");
        setId(existingTag, 201L, Tag.class);

        when(taskRepository.findById(10L)).thenReturn(Optional.of(task));
        when(tagRepository.findByName("backend")).thenReturn(Optional.of(existingTag));
        when(taskRepository.save(task)).thenReturn(task);

        TaskResponse response = taskService.addTagToTask(10L, new AddTagRequest("backend"));

        assertEquals(List.of("backend"), response.tags());
        verify(tagRepository).findByName("backend");
        verify(tagRepository, never()).save(any(Tag.class));
    }

    private void setId(Object entity, Long id, Class<?> entityClass) throws Exception {
        Field idField = entityClass.getDeclaredField("id");
        idField.setAccessible(true);
        idField.set(entity, id);
    }

    private void setId(Task task, Long id) throws Exception {
        setId(task, id, Task.class);
    }
}
