package com.taskflow.taskservice.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.taskflow.taskservice.dto.AddTagRequest;
import com.taskflow.taskservice.dto.CommentResponse;
import com.taskflow.taskservice.dto.CreateCommentRequest;
import com.taskflow.taskservice.dto.TaskResponse;
import com.taskflow.taskservice.entity.TaskStatus;
import com.taskflow.taskservice.exception.GlobalExceptionHandler;
import com.taskflow.taskservice.exception.TaskNotFoundException;
import com.taskflow.taskservice.service.TaskService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDateTime;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(TaskController.class)
@Import(GlobalExceptionHandler.class)
class TaskControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private TaskService taskService;

    @Test
    void shouldAddCommentToTask() throws Exception {
        TaskResponse response = new TaskResponse(
                1L,
                "Finish task-service",
                "Implement comments and tags",
                TaskStatus.NEW,
                7L,
                LocalDateTime.of(2026, 4, 12, 11, 30),
                List.of(new CommentResponse(100L, "Looks good", LocalDateTime.of(2026, 4, 12, 11, 31))),
                List.of("backend")
        );

        when(taskService.addCommentToTask(any(Long.class), any(CreateCommentRequest.class))).thenReturn(response);

        mockMvc.perform(post("/tasks/1/comments")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new CreateCommentRequest("Looks good"))))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.comments[0].id").value(100))
                .andExpect(jsonPath("$.comments[0].content").value("Looks good"))
                .andExpect(jsonPath("$.tags[0]").value("backend"));
    }

    @Test
    void shouldAddTagToTask() throws Exception {
        TaskResponse response = new TaskResponse(
                1L,
                "Finish task-service",
                "Implement comments and tags",
                TaskStatus.NEW,
                7L,
                LocalDateTime.of(2026, 4, 12, 11, 30),
                List.of(),
                List.of("backend", "jpa")
        );

        when(taskService.addTagToTask(any(Long.class), any(AddTagRequest.class))).thenReturn(response);

        mockMvc.perform(post("/tasks/1/tags")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new AddTagRequest("jpa"))))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.tags[0]").value("backend"))
                .andExpect(jsonPath("$.tags[1]").value("jpa"));
    }

    @Test
    void shouldReturnNotFoundWhenAddingCommentToMissingTask() throws Exception {
        when(taskService.addCommentToTask(any(Long.class), any(CreateCommentRequest.class)))
                .thenThrow(new TaskNotFoundException("Task not found with id: 99"));

        mockMvc.perform(post("/tasks/99/comments")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new CreateCommentRequest("Missing task"))))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.error").value("Not Found"))
                .andExpect(jsonPath("$.message").value("Task not found with id: 99"))
                .andExpect(jsonPath("$.path").value("/tasks/99/comments"));
    }

    @Test
    void shouldReturnBadRequestWhenTagNameIsBlank() throws Exception {
        mockMvc.perform(post("/tasks/1/tags")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new AddTagRequest(" "))))
                .andExpect(status().isBadRequest());
    }
}
