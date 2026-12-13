package com.eskov.service.service;

import com.eskov.service.dto.UserRequestDto;
import com.eskov.service.dto.UserResponseDto;
import com.eskov.service.entity.User;
import com.eskov.service.dto.OperationType;
import com.eskov.service.dto.UserEventDto;
import com.eskov.service.kafka.UserEventProducer;
import com.eskov.service.exception.UserAlreadyExistsException;
import com.eskov.service.exception.UserNotFoundException;
import com.eskov.service.mapper.UserMapper;
import com.eskov.service.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Spy;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class UserServiceImplTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private UserEventProducer userEventProducer;

    @Spy
    private UserMapper userMapper = new UserMapper();

    @InjectMocks
    private UserServiceImpl userService;

    @Test
    void createUser_Success() {
        UserRequestDto request = new UserRequestDto("Dmitry", "dmitry66@gmail.com", 30);
        User savedEntity = new User("Dmitry", "dmitry66@gmail.com", 30);
        savedEntity.setId(1L);
        savedEntity.setCreatedAt(LocalDateTime.now());

        when(userRepository.existsByEmail("dmitry66@gmail.com")).thenReturn(false);
        when(userRepository.save(any(User.class))).thenReturn(savedEntity);

        UserResponseDto result = userService.createUser(request);

        ArgumentCaptor<User> userCaptor = ArgumentCaptor.forClass(User.class);
        verify(userRepository).save(userCaptor.capture());
        User captured = userCaptor.getValue();

        assertEquals("Dmitry", captured.getName());
        assertEquals("dmitry66@gmail.com", captured.getEmail());
        assertEquals(30, captured.getAge());

        assertNotNull(result);
        assertEquals(1L, result.id());
        assertEquals("Dmitry", result.name());

        verify(userEventProducer).sendUserEvent(new UserEventDto("dmitry66@gmail.com", OperationType.CREATED));
    }

    @Test
    void createUser_DuplicateEmail_ThrowsException() {
        UserRequestDto request = new UserRequestDto("Alex", "alex99@mail.ru", 27);
        when(userRepository.existsByEmail("alex99@mail.ru")).thenReturn(true);

        assertThrows(UserAlreadyExistsException.class, () -> userService.createUser(request));

        verify(userRepository, never()).save(any());
        verify(userEventProducer, never()).sendUserEvent(any());
    }

    @Test
    void getUserById_Success() {
        User user = new User("Alex", "alex@test.com", 30);
        user.setId(1L);
        when(userRepository.findById(1L)).thenReturn(Optional.of(user));

        UserResponseDto result = userService.getUserById(1L);

        assertEquals(1L, result.id());
        assertEquals("alex@test.com", result.email());
    }

    @Test
    void getUserById_NotFound_ThrowsException() {
        when(userRepository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(UserNotFoundException.class, () -> userService.getUserById(99L));
    }

    @Test
    void getUserByEmail_Success() {
        User user = new User("Olga", "olga@test.com", 24);
        user.setId(2L);
        when(userRepository.findByEmail("olga@test.com")).thenReturn(Optional.of(user));

        UserResponseDto result = userService.getUserByEmail("olga@test.com");

        assertEquals("Olga", result.name());
        assertEquals("olga@test.com", result.email());
    }

    @Test
    void getUserByEmail_NotFound_ThrowsException() {
        when(userRepository.findByEmail("unknown@test.com")).thenReturn(Optional.empty());

        assertThrows(UserNotFoundException.class, () -> userService.getUserByEmail("unknown@test.com"));
    }

    @Test
    void getAllUsers_DelegatesToRepository() {
        List<User> list = List.of(
                new User("Alex", "alex@net.com", 20),
                new User("Maria", "maria@net.com", 25),
                new User("Ivan", "ivan@net.com", 32)
        );
        when(userRepository.findAll()).thenReturn(list);

        List<UserResponseDto> result = userService.getAllUsers();

        assertEquals(3, result.size());
        assertEquals("Alex", result.get(0).name());
        assertEquals("Maria", result.get(1).name());
        assertEquals("Ivan", result.get(2).name());
        verify(userRepository).findAll();
    }

    @Test
    void findUsersByFilter_Success() {
        List<User> expected = List.of(new User("Max", "max@test.com", 28));
        when(userRepository.findByNameAndAge("Max", 28)).thenReturn(expected);

        List<UserResponseDto> actual = userService.findUsersByFilter("Max", 28);

        assertEquals(1, actual.size());
        assertEquals("Max", actual.get(0).name());
        assertEquals(28, actual.get(0).age());
    }

    @Test
    void updateUser_Success() {
        User existing = new User("alex", "alex99@test.com", 27);
        existing.setId(1L);
        UserRequestDto updateRequest = new UserRequestDto("NewAlex", "newalex99@test.com", 28);

        when(userRepository.findById(1L)).thenReturn(Optional.of(existing));
        when(userRepository.existsByEmail("newalex99@test.com")).thenReturn(false);
        when(userRepository.save(existing)).thenReturn(existing);

        UserResponseDto updated = userService.updateUser(1L, updateRequest);

        assertEquals("NewAlex", existing.getName());
        assertEquals("newalex99@test.com", existing.getEmail());
        assertEquals(28, existing.getAge());
        assertEquals("NewAlex", updated.name());
        verify(userRepository).save(existing);
    }

    @Test
    void updateUser_EmailTakenByAnotherUser_ThrowsException() {
        User targetUser = new User("Alex", "alex99@test.com", 27);
        targetUser.setId(1L);
        UserRequestDto updateRequest = new UserRequestDto("Alex", "dmitry@test.com", 27);

        when(userRepository.findById(1L)).thenReturn(Optional.of(targetUser));
        when(userRepository.existsByEmail("dmitry@test.com")).thenReturn(true);

        assertThrows(UserAlreadyExistsException.class, () -> userService.updateUser(1L, updateRequest));

        verify(userRepository, never()).save(any());
    }

    @Test
    void updateUser_UserNotFound_ThrowsException() {
        UserRequestDto updateRequest = new UserRequestDto("Petr", "petr@test.com", 35);
        when(userRepository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(UserNotFoundException.class, () -> userService.updateUser(99L, updateRequest));

        verify(userRepository, never()).save(any());
    }

    @Test
    void deleteUser_Success() {
        User existing = new User("DeletedDmitry", "deldmitry@test.com", 22);
        existing.setId(1L);
        when(userRepository.findById(1L)).thenReturn(Optional.of(existing));

        userService.deleteUser(1L);

        verify(userRepository).delete(existing);
        verify(userEventProducer).sendUserEvent(new UserEventDto("deldmitry@test.com", OperationType.DELETED));
    }

    @Test
    void deleteUser_NotFound_ThrowsException() {
        when(userRepository.findById(1L)).thenReturn(Optional.empty());

        assertThrows(UserNotFoundException.class, () -> userService.deleteUser(1L));

        verify(userRepository, never()).delete(any());
        verify(userEventProducer, never()).sendUserEvent(any());
    }
}
