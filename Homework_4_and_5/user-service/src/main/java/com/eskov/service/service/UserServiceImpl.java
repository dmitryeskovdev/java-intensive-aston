package com.eskov.service.service;

import com.eskov.service.dto.OperationType;
import com.eskov.service.dto.UserEventDto;
import com.eskov.service.dto.UserRequestDto;
import com.eskov.service.dto.UserResponseDto;
import com.eskov.service.entity.User;
import com.eskov.service.exception.UserAlreadyExistsException;
import com.eskov.service.exception.UserNotFoundException;
import com.eskov.service.kafka.UserEventProducer;
import com.eskov.service.mapper.UserMapper;
import com.eskov.service.repository.UserRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional(readOnly = true)
public class UserServiceImpl implements UserService {

    private static final Logger log = LoggerFactory.getLogger(UserServiceImpl.class);

    private final UserRepository userRepository;
    private final UserMapper userMapper;
    private final UserEventProducer userEventProducer;

    public UserServiceImpl(UserRepository userRepository,
                           UserMapper userMapper,
                           UserEventProducer userEventProducer) {
        this.userRepository = userRepository;
        this.userMapper = userMapper;
        this.userEventProducer = userEventProducer;
    }

    @Override
    @Transactional
    public UserResponseDto createUser(UserRequestDto requestDto) {

        if (userRepository.existsByEmail(requestDto.email())) {
            throw new UserAlreadyExistsException("Пользователь с email '" + requestDto.email() + "' уже существует");
        }

        User user = userMapper.toEntity(requestDto);
        User savedUser = userRepository.save(user);

        log.info("User created: id={}, name='{}', email='{}', age={}",
                savedUser.getId(), savedUser.getName(), savedUser.getEmail(), savedUser.getAge());

        userEventProducer.sendUserEvent(new UserEventDto(savedUser.getEmail(), OperationType.CREATED));

        return userMapper.toResponseDto(savedUser);
    }

    @Override
    public UserResponseDto getUserById(Long id) {

        User user = userRepository.findById(id)
                .orElseThrow(() -> new UserNotFoundException("Пользователь с id " + id + " не найден"));

        return userMapper.toResponseDto(user);
    }

    @Override
    public UserResponseDto getUserByEmail(String email) {

        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new UserNotFoundException("Пользователь с email '" + email + "' не найден"));

        return userMapper.toResponseDto(user);
    }

    @Override
    public List<UserResponseDto> getAllUsers() {

        return userRepository.findAll().stream()
                .map(userMapper::toResponseDto)
                .toList();
    }

    @Override
    public List<UserResponseDto> findUsersByFilter(String name, Integer age) {
        boolean hasName = name != null && !name.isBlank();
        boolean hasAge = age != null;

        if (!hasName && !hasAge) {
            throw new IllegalArgumentException("Необходимо указать хотя бы один параметр поиска: name или age");
        }

        List<User> users;
        if (hasName && hasAge) {
            users = userRepository.findByNameAndAge(name, age);
        } else if (hasName) {
            users = userRepository.findByName(name);
        } else {
            users = userRepository.findByAge(age);
        }

        return users.stream()
                .map(userMapper::toResponseDto)
                .toList();
    }

    @Override
    @Transactional
    public UserResponseDto updateUser(Long id, UserRequestDto requestDto) {

        User existingUser = userRepository.findById(id)
                .orElseThrow(() -> new UserNotFoundException("Пользователь с id " + id + " не найден"));

        if (!existingUser.getEmail().equals(requestDto.email()) && userRepository.existsByEmail(requestDto.email())) {
            throw new UserAlreadyExistsException("Email '" + requestDto.email() + "' уже занят другим пользователем");
        }

        userMapper.updateEntityFromDto(requestDto, existingUser);
        User updatedUser = userRepository.save(existingUser);

        log.info("User updated: id={}, name='{}', email='{}', age={}",
                updatedUser.getId(), updatedUser.getName(), updatedUser.getEmail(), updatedUser.getAge());

        return userMapper.toResponseDto(updatedUser);
    }

    @Override
    @Transactional
    public void deleteUser(Long id) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new UserNotFoundException("Пользователь с id " + id + " не найден"));

        String userEmail = user.getEmail();
        userRepository.delete(user);

        log.info("User deleted: id={}, name='{}', email='{}', age={}",
                user.getId(), user.getName(), user.getEmail(), user.getAge());

        userEventProducer.sendUserEvent(new UserEventDto(userEmail, OperationType.DELETED));
    }
}
