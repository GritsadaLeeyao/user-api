package com.bbl.userapi.controller;

import com.bbl.userapi.exception.UserNotFoundException;
import com.bbl.userapi.model.User;
import com.bbl.userapi.service.UserService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(UserController.class)
class UserControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private UserService userService;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void getAllUsers_returns200WithList() throws Exception {
        when(userService.findAll()).thenReturn(List.of(
                User.builder().id(1L).name("Leanne Graham").username("Bret")
                        .email("Sincere@april.biz").build()
        ));

        mockMvc.perform(get("/users"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(1))
                .andExpect(jsonPath("$[0].username").value("Bret"));
    }

    @Test
    void getUserById_existingId_returns200() throws Exception {
        when(userService.findById(1L)).thenReturn(
                User.builder().id(1L).name("Leanne Graham").username("Bret")
                        .email("Sincere@april.biz").build()
        );

        mockMvc.perform(get("/users/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Leanne Graham"));
    }

    @Test
    void getUserById_missingId_returns404() throws Exception {
        when(userService.findById(999L)).thenThrow(new UserNotFoundException(999L));

        mockMvc.perform(get("/users/999"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.message").value("User with id 999 not found"));
    }

    @Test
    void createUser_validBody_returns201WithLocation() throws Exception {
        User input = User.builder()
                .name("New User").username("newbie").email("new@example.com").build();
        User saved = User.builder()
                .id(10L).name("New User").username("newbie").email("new@example.com").build();

        when(userService.create(any(User.class))).thenReturn(saved);

        mockMvc.perform(post("/users")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(input)))
                .andExpect(status().isCreated())
                .andExpect(header().string("Location", "/users/10"))
                .andExpect(jsonPath("$.id").value(10));
    }

    @Test
    void createUser_missingName_returns400() throws Exception {
        User invalid = User.builder()
                .username("nameless").email("x@example.com").build(); // no name

        mockMvc.perform(post("/users")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(invalid)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.name").value("name is required"));

        verify(userService, never()).create(any());
    }

    @Test
    void createUser_invalidEmail_returns400() throws Exception {
        User invalid = User.builder()
                .name("X").username("x").email("not-an-email").build();

        mockMvc.perform(post("/users")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(invalid)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.email").exists());
    }

    @Test
    void updateUser_existingId_returns200() throws Exception {
        User input = User.builder()
                .name("Updated").username("upd").email("upd@example.com").build();
        User updated = User.builder()
                .id(1L).name("Updated").username("upd").email("upd@example.com").build();

        when(userService.update(eq(1L), any(User.class))).thenReturn(updated);

        mockMvc.perform(put("/users/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(input)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Updated"));
    }

    @Test
    void updateUser_missingId_returns404() throws Exception {
        User input = User.builder()
                .name("X").username("x").email("x@example.com").build();

        when(userService.update(eq(999L), any(User.class)))
                .thenThrow(new UserNotFoundException(999L));

        mockMvc.perform(put("/users/999")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(input)))
                .andExpect(status().isNotFound());
    }

    @Test
    void deleteUser_existingId_returns204() throws Exception {
        doNothing().when(userService).delete(1L);

        mockMvc.perform(delete("/users/1"))
                .andExpect(status().isNoContent());
    }

    @Test
    void deleteUser_missingId_returns404() throws Exception {
        doThrow(new UserNotFoundException(999L)).when(userService).delete(999L);

        mockMvc.perform(delete("/users/999"))
                .andExpect(status().isNotFound());
    }
}
