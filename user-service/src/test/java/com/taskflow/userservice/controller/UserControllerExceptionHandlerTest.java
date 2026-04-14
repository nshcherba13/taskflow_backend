package com.taskflow.userservice.controller;

import com.taskflow.userservice.dto.CreateUserRequest;
import com.taskflow.userservice.exception.EmailAlreadyExistsException;
import com.taskflow.userservice.exception.GlobalExceptionHandler;
import com.taskflow.userservice.exception.UserNotFoundException;
import com.taskflow.userservice.service.UserService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(UserController.class)
@Import(GlobalExceptionHandler.class)
class UserControllerExceptionHandlerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
    private UserService userService;

    @Test
    void shouldReturnNotFoundResponseWhenUserDoesNotExist() throws Exception {
        when(userService.getUserById(42L))
                .thenThrow(new UserNotFoundException("User not found with id: 42"));

        mockMvc.perform(get("/users/42"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.error").value("Not Found"))
                .andExpect(jsonPath("$.message").value("User not found with id: 42"))
                .andExpect(jsonPath("$.path").value("/users/42"));
    }

    @Test
    void shouldReturnConflictResponseWhenEmailAlreadyExists() throws Exception {
        CreateUserRequest request = new CreateUserRequest("Alice", "alice@example.com");
        when(userService.createUser(any(CreateUserRequest.class)))
                .thenThrow(new EmailAlreadyExistsException("User with email alice@example.com already exists"));

        mockMvc.perform(post("/users")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.status").value(409))
                .andExpect(jsonPath("$.error").value("Conflict"))
                .andExpect(jsonPath("$.message").value("User with email alice@example.com already exists"))
                .andExpect(jsonPath("$.path").value("/users"));
    }
}
