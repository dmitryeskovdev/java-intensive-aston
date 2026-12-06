package com.eskov.service.mapper;

import com.eskov.service.dto.UserRequestDto;
import com.eskov.service.dto.UserResponseDto;
import com.eskov.service.entity.User;
import org.springframework.stereotype.Component;

@Component
public class UserMapper {

    public User toEntity(UserRequestDto dto) {
        if (dto == null) {
            return null;
        }
        return new User(dto.name(), dto.email(), dto.age());
    }

    public UserResponseDto toResponseDto(User user) {
        if (user == null) {
            return null;
        }
        return new UserResponseDto(
                user.getId(),
                user.getName(),
                user.getEmail(),
                user.getAge(),
                user.getCreatedAt()
        );
    }

    public void updateEntityFromDto(UserRequestDto dto, User user) {
        if (dto == null || user == null) {
            return;
        }
        user.setName(dto.name());
        user.setEmail(dto.email());
        user.setAge(dto.age());
    }
}