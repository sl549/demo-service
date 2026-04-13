package com.demo.inmar.repository;

import com.demo.inmar.config.RepositoryTest;
import com.demo.inmar.models.entity.UserEntity;
import com.demo.inmar.utils.ServiceUtils;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;

@RepositoryTest
class UserRepositoryTest {

    @Autowired
    UserRepository userRepository;

    private UserEntity buildUser(String suffix) {
        UserEntity user = new UserEntity();
        user.setUsername("user_" + suffix);
        user.setEmail("user_" + suffix + "@example.com");
        user.setPassword("hashed_password");
        user.setRole("ROLE_USER");
        return user;
    }

    @Test
    @DisplayName("should save and find user by username")
    void shouldSaveAndFindByUsername() {
        String suffix = ServiceUtils.guidGenerator();
        UserEntity saved = userRepository.save(buildUser(suffix));

        Optional<UserEntity> found = userRepository.findByUsername("user_" + suffix);

        assertThat(found).isPresent();
        assertThat(found.get().getEmail()).isEqualTo("user_" + suffix + "@example.com");
        assertThat(found.get().getRole()).isEqualTo("ROLE_USER");
    }

    @Test
    @DisplayName("should return empty when username not found")
    void shouldReturnEmptyForUnknownUsername() {
        Optional<UserEntity> found = userRepository.findByUsername("does_not_exist");
        assertThat(found).isEmpty();
    }

    @Test
    @DisplayName("existsByUsername should return true when user exists")
    void shouldReturnTrueWhenUsernameExists() {
        String suffix = ServiceUtils.guidGenerator();
        userRepository.save(buildUser(suffix));

        assertThat(userRepository.existsByUsername("user_" + suffix)).isTrue();
    }

    @Test
    @DisplayName("existsByUsername should return false when user does not exist")
    void shouldReturnFalseWhenUsernameAbsent() {
        assertThat(userRepository.existsByUsername("ghost_user")).isFalse();
    }

    @Test
    @DisplayName("existsByEmail should return true when email exists")
    void shouldReturnTrueWhenEmailExists() {
        String suffix = ServiceUtils.guidGenerator();
        userRepository.save(buildUser(suffix));

        assertThat(userRepository.existsByEmail("user_" + suffix + "@example.com")).isTrue();
    }

    @Test
    @DisplayName("existsByEmail should return false when email does not exist")
    void shouldReturnFalseWhenEmailAbsent() {
        assertThat(userRepository.existsByEmail("ghost@example.com")).isFalse();
    }
}
