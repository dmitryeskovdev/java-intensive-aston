package com.eskov.service.dto;

public record UserEventDto(
        String email,
        OperationType operation
) { }
