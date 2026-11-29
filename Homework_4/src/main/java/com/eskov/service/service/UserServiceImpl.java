package com.eskov.service.service;

import com.eskov.service.dto.UserRequestDto;
import com.eskov.service.dto.UserResponseDto;
import com.eskov.service.entity.User;
import com.eskov.service.exception.UserAlreadyExistsException;
import com.eskov.service.exception.UserNotFoundException;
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

    public UserServiceImpl(UserRepository userRepository, UserMapper userMapper) {
        this.userRepository = userRepository;
        this.userMapper = userMapper;
    }

    @Override
    @Transactional
    public UserResponseDto createUser(UserRequestDto requestDto) {

        if (userRepository.existsByEmail(requestDto.email())) {
            throw new UserAlreadyExistsException("Пользователь с email '" + requestDto.email() + "' уже существует");
        }

        User user = userMapper.toEntity(requestDto);
        User savedUser = userRepository.save(user);

        log.info("Пользователь успешно создан с id: {}", savedUser.getId());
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

        return userRepository.findByNameAndAge(name, age).stream()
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

        log.info("Пользователь с id {} успешно обновлен", updatedUser.getId());
        return userMapper.toResponseDto(updatedUser);
    }

    @Override
    @Transactional
    public void deleteUser(Long id) {

        if (!userRepository.existsById(id)) {
            throw new UserNotFoundException("Пользователь с id " + id + " не найден");
        }

        userRepository.deleteById(id);
        log.info("Пользователь с id {} успешно удален", id);
    }
}
