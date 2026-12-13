package com.eskov.service.controller;

import com.eskov.service.assembler.UserModelAssembler;
import com.eskov.service.dto.UserRequestDto;
import com.eskov.service.dto.UserResponseDto;
import com.eskov.service.exception.GlobalExceptionHandler;
import com.eskov.service.exception.UserAlreadyExistsException;
import com.eskov.service.exception.UserNotFoundException;
import com.eskov.service.service.UserService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDateTime;
import java.util.List;

import static org.hamcrest.Matchers.endsWith;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(UserController.class)
@Import({GlobalExceptionHandler.class, UserModelAssembler.class})
class UserControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockitoBean
    private UserService userService;

    @Test
    void createUser_ValidRequest_Returns201Created() throws Exception {
        UserRequestDto request = new UserRequestDto("Иван", "ivan@example.com", 25);
        UserResponseDto response = new UserResponseDto(1L, "Иван", "ivan@example.com", 25, LocalDateTime.now());

        when(userService.createUser(any(UserRequestDto.class))).thenReturn(response);

        mockMvc.perform(post("/api/v1/users")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(header().string("Location", endsWith("/api/v1/users/1")))
                .andExpect(jsonPath("$.id").value(1L))
                .andExpect(jsonPath("$.name").value("Иван"))
                .andExpect(jsonPath("$.email").value("ivan@example.com"))
                .andExpect(jsonPath("$.age").value(25))
                .andExpect(jsonPath("$._links.self.href", endsWith("/api/v1/users/1")))
                .andExpect(jsonPath("$._links.all-users.href", endsWith("/api/v1/users")))
                .andExpect(jsonPath("$._links.update.href", endsWith("/api/v1/users/1")))
                .andExpect(jsonPath("$._links.delete.href", endsWith("/api/v1/users/1")));
    }

    @Test
    void createUser_InvalidPatternsAndAge_Returns400BadRequest() throws Exception {
        UserRequestDto invalidRequest = new UserRequestDto("Alex 123", "bad_email@mail.com", 17);

        mockMvc.perform(post("/api/v1/users")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(invalidRequest)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.title").value("Ошибка валидации"))
                .andExpect(jsonPath("$.errors.name").exists())
                .andExpect(jsonPath("$.errors.email").exists())
                .andExpect(jsonPath("$.errors.age").exists());

        verifyNoInteractions(userService);
    }

    @Test
    void createUser_AgeAbove80_Returns400BadRequest() throws Exception {
        UserRequestDto invalidRequest = new UserRequestDto("Bob", "bob@mail.com", 81);

        mockMvc.perform(post("/api/v1/users")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(invalidRequest)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.age").exists());

        verifyNoInteractions(userService);
    }

    @Test
    void createUser_DuplicateEmail_Returns409Conflict() throws Exception {
        UserRequestDto request = new UserRequestDto("Иван", "ivan@example.com", 25);

        when(userService.createUser(any(UserRequestDto.class)))
                .thenThrow(new UserAlreadyExistsException("Пользователь с email 'ivan@example.com' уже существует"));

        mockMvc.perform(post("/api/v1/users")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.title").value("Конфликт уникальных данных"));
    }

    @Test
    void getUserById_ExistingId_Returns200Ok() throws Exception {
        UserResponseDto response = new UserResponseDto(1L, "Анна", "anna@example.com", 30, LocalDateTime.now());
        when(userService.getUserById(1L)).thenReturn(response);

        mockMvc.perform(get("/api/v1/users/{id}", 1L))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1L))
                .andExpect(jsonPath("$.email").value("anna@example.com"))
                .andExpect(jsonPath("$._links.self.href", endsWith("/api/v1/users/1")))
                .andExpect(jsonPath("$._links.by-email.href", endsWith("/api/v1/users/by-email?email=anna%40example.com")));
    }

    @Test
    void getUserById_NegativeOrZeroId_Returns400BadRequest() throws Exception {
        mockMvc.perform(get("/api/v1/users/{id}", -5L))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.title").value("Некорректный параметр запроса"));

        mockMvc.perform(get("/api/v1/users/{id}", 0L))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.title").value("Некорректный параметр запроса"));

        verifyNoInteractions(userService);
    }

    @Test
    void getUserById_NonExistingId_Returns404NotFound() throws Exception {
        when(userService.getUserById(99L))
                .thenThrow(new UserNotFoundException("Пользователь с id 99 не найден"));

        mockMvc.perform(get("/api/v1/users/{id}", 99L))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.title").value("Пользователь не найден"));
    }

    @Test
    void getAllUsers_ReturnsListOfUsers() throws Exception {
        List<UserResponseDto> users = List.of(
                new UserResponseDto(1L, "Иван", "ivan@example.com", 25, LocalDateTime.now()),
                new UserResponseDto(2L, "Мария", "maria@example.com", 28, LocalDateTime.now())
        );
        when(userService.getAllUsers()).thenReturn(users);

        mockMvc.perform(get("/api/v1/users"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$._embedded.userResponseDtoList.length()").value(2))
                .andExpect(jsonPath("$._embedded.userResponseDtoList[0].name").value("Иван"))
                .andExpect(jsonPath("$._embedded.userResponseDtoList[0]._links.self.href", endsWith("/api/v1/users/1")))
                .andExpect(jsonPath("$._embedded.userResponseDtoList[1].name").value("Мария"))
                .andExpect(jsonPath("$._links.self.href", endsWith("/api/v1/users")));
    }

    @Test
    void updateUser_ValidRequest_Returns200Ok() throws Exception {
        UserRequestDto updateRequest = new UserRequestDto("UpIvan", "ivannew@example.com", 26);
        UserResponseDto updatedResponse = new UserResponseDto(1L, "UpIvan", "ivannew@example.com", 26, LocalDateTime.now());

        when(userService.updateUser(eq(1L), any(UserRequestDto.class))).thenReturn(updatedResponse);

        mockMvc.perform(put("/api/v1/users/{id}", 1L)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(updateRequest)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("UpIvan"))
                .andExpect(jsonPath("$.age").value(26))
                .andExpect(jsonPath("$._links.self.href", endsWith("/api/v1/users/1")));
    }

    @Test
    void deleteUser_ExistingId_Returns204NoContent() throws Exception {
        doNothing().when(userService).deleteUser(1L);

        mockMvc.perform(delete("/api/v1/users/{id}", 1L))
                .andExpect(status().isNoContent());
    }

    @Test
    void deleteUser_InvalidId_Returns400BadRequest() throws Exception {
        mockMvc.perform(delete("/api/v1/users/{id}", 0L))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.title").value("Некорректный параметр запроса"));

        verifyNoInteractions(userService);
    }

    @Test
    void deleteUser_NonExistingId_Returns404NotFound() throws Exception {
        doThrow(new UserNotFoundException("Пользователь с id 99 не найден"))
                .when(userService).deleteUser(99L);

        mockMvc.perform(delete("/api/v1/users/{id}", 99L))
                .andExpect(status().isNotFound());
    }
}
