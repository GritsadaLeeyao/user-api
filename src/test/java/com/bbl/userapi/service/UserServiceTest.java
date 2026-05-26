package com.bbl.userapi.service;

import com.bbl.userapi.exception.UserNotFoundException;
import com.bbl.userapi.model.User;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class UserServiceTest {

    private UserService service;

    @BeforeEach
    void setUp() {
        service = new UserService();
        service.seed(); // package-private; same package
    }

    @Test
    void findAll_returnsSeededUsers() {
        List<User> users = service.findAll();
        assertThat(users).hasSize(3);
        assertThat(users).extracting(User::getUsername)
                .containsExactlyInAnyOrder("Bret", "Antonette", "Samantha");
    }

    @Test
    void findById_existingId_returnsUser() {
        User user = service.findById(1L);
        assertThat(user.getName()).isEqualTo("Leanne Graham");
    }

    @Test
    void findById_missingId_throws() {
        assertThatThrownBy(() -> service.findById(999L))
                .isInstanceOf(UserNotFoundException.class)
                .hasMessageContaining("999");
    }

    @Test
    void create_assignsIdAndStoresUser() {
        User input = User.builder()
                .name("Test User")
                .username("tester")
                .email("test@example.com")
                .build();

        User created = service.create(input);

        assertThat(created.getId()).isNotNull();
        assertThat(service.findAll()).hasSize(4);
        assertThat(service.findById(created.getId()).getEmail()).isEqualTo("test@example.com");
    }

    @Test
    void update_existingUser_replacesFields() {
        User update = User.builder()
                .name("Updated Name")
                .username("updated")
                .email("updated@example.com")
                .build();

        User result = service.update(1L, update);

        assertThat(result.getId()).isEqualTo(1L);
        assertThat(result.getName()).isEqualTo("Updated Name");
        assertThat(service.findById(1L).getEmail()).isEqualTo("updated@example.com");
    }

    @Test
    void update_missingUser_throws() {
        User update = User.builder()
                .name("x").username("x").email("x@x.com").build();

        assertThatThrownBy(() -> service.update(999L, update))
                .isInstanceOf(UserNotFoundException.class);
    }

    @Test
    void delete_existingUser_removesIt() {
        service.delete(1L);
        assertThat(service.findAll()).hasSize(2);
        assertThatThrownBy(() -> service.findById(1L))
                .isInstanceOf(UserNotFoundException.class);
    }

    @Test
    void delete_missingUser_throws() {
        assertThatThrownBy(() -> service.delete(999L))
                .isInstanceOf(UserNotFoundException.class);
    }
}
