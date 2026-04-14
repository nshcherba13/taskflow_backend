package com.taskflow.taskservice.service;

import com.taskflow.taskservice.exception.UserNotFoundException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatusCode;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

@Component
public class UserServiceClient {

    private final RestClient restClient;

    public UserServiceClient(@Value("${user-service.url}") String userServiceUrl) {
        this.restClient = RestClient.builder()
                .baseUrl(userServiceUrl)
                .build();
    }

    public boolean userExists(Long userId) {
        try {
            restClient.get()
                    .uri("/users/{id}", userId)
                    .retrieve()
                    .onStatus(HttpStatusCode::is4xxClientError, (request, response) -> {
                        throw new UserNotFoundException("User not found with id: " + userId);
                    })
                    .toBodilessEntity();
            return true;
        } catch (UserNotFoundException exception) {
            return false;
        } catch (RestClientException exception) {
            throw new IllegalStateException("Failed to verify user with id: " + userId, exception);
        }
    }
}
