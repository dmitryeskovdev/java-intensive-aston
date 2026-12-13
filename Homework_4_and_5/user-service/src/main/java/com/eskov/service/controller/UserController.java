package com.eskov.service.controller;

import com.eskov.service.assembler.UserModelAssembler;
import com.eskov.service.dto.UserRequestDto;
import com.eskov.service.dto.UserResponseDto;
import com.eskov.service.service.UserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Positive;
import org.springframework.hateoas.CollectionModel;
import org.springframework.hateoas.EntityModel;
import org.springframework.hateoas.IanaLinkRelations;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.linkTo;
import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.methodOn;

/**
 * REST-контроллер для управления пользователями с поддержкой HATEOAS и OpenAPI.
 */
@Validated
@RestController
@RequestMapping("/api/v1/users")
@Tag(name = "Users", description = "Операции создания, поиска, обновления и удаления пользователей")
public class UserController {

    private final UserService userService;
    private final UserModelAssembler assembler;

    public UserController(UserService userService, UserModelAssembler assembler) {
        this.userService = userService;
        this.assembler = assembler;
    }

    @Operation(summary = "Создать нового пользователя", description = "Регистрирует пользователя, отправляет событие в Kafka и возвращает ресурс со ссылками HATEOAS")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Пользователь успешно создан"),
            @ApiResponse(responseCode = "400", description = "Ошибка валидации входных данных",
                    content = @Content(schema = @Schema(implementation = ProblemDetail.class))),
            @ApiResponse(responseCode = "409", description = "Пользователь с таким email уже существует",
                    content = @Content(schema = @Schema(implementation = ProblemDetail.class)))
    })
    @PostMapping
    public ResponseEntity<EntityModel<UserResponseDto>> createUser(@Valid @RequestBody UserRequestDto requestDto) {
        UserResponseDto createdUser = userService.createUser(requestDto);
        EntityModel<UserResponseDto> entityModel = assembler.toModel(createdUser);

        return ResponseEntity
                .created(entityModel.getRequiredLink(IanaLinkRelations.SELF).toUri())
                .body(entityModel);
    }

    @Operation(summary = "Получить пользователя по ID", description = "Возвращает данные пользователя и навигационные ссылки по его идентификатору")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Пользователь найден"),
            @ApiResponse(responseCode = "400", description = "Некорректный формат ID",
                    content = @Content(schema = @Schema(implementation = ProblemDetail.class))),
            @ApiResponse(responseCode = "404", description = "Пользователь не найден",
                    content = @Content(schema = @Schema(implementation = ProblemDetail.class)))
    })
    @GetMapping("/{id}")
    public ResponseEntity<EntityModel<UserResponseDto>> getUserById(
            @Parameter(description = "Идентификатор пользователя", example = "1")
            @PathVariable @Positive(message = "ID должен быть положительным числом") Long id
    ) {
        UserResponseDto user = userService.getUserById(id);
        return ResponseEntity.ok(assembler.toModel(user));
    }

    @Operation(summary = "Получить пользователя по email", description = "Выполняет поиск пользователя по точному совпадению адреса электронной почты")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Пользователь найден"),
            @ApiResponse(responseCode = "404", description = "Пользователь с указанным email не найден",
                    content = @Content(schema = @Schema(implementation = ProblemDetail.class)))
    })
    @GetMapping("/by-email")
    public ResponseEntity<EntityModel<UserResponseDto>> getUserByEmail(
            @Parameter(description = "Email пользователя", example = "ivanov@example.com")
            @RequestParam String email
    ) {
        UserResponseDto user = userService.getUserByEmail(email);
        return ResponseEntity.ok(assembler.toModel(user));
    }

    @Operation(summary = "Получить список всех пользователей", description = "Возвращает коллекцию всех пользователей с HATEOAS-ссылками для каждого элемента и всей коллекции")
    @ApiResponse(responseCode = "200", description = "Список пользователей успешно получен")
    @GetMapping
    public ResponseEntity<CollectionModel<EntityModel<UserResponseDto>>> getAllUsers() {
        List<UserResponseDto> users = userService.getAllUsers();
        return ResponseEntity.ok(assembler.toCollectionModel(users));
    }

    @Operation(summary = "Поиск пользователей по фильтру", description = "Фильтрует пользователей по имени и/или возрасту")
    @ApiResponse(responseCode = "200", description = "Результаты поиска успешно получены")
    @GetMapping("/search")
    public ResponseEntity<CollectionModel<EntityModel<UserResponseDto>>> findUsersByFilter(
            @Parameter(description = "Имя пользователя для фильтрации", example = "Иван")
            @RequestParam(required = false) String name,
            @Parameter(description = "Возраст пользователя для фильтрации", example = "25")
            @RequestParam(required = false) Integer age
    ) {
        List<EntityModel<UserResponseDto>> users = userService.findUsersByFilter(name, age).stream()
                .map(assembler::toModel)
                .toList();

        CollectionModel<EntityModel<UserResponseDto>> collectionModel = CollectionModel.of(users,
                linkTo(methodOn(UserController.class).findUsersByFilter(name, age)).withSelfRel(),
                linkTo(methodOn(UserController.class).getAllUsers()).withRel("all-users")
        );
        return ResponseEntity.ok(collectionModel);
    }

    @Operation(summary = "Обновить данные пользователя", description = "Обновляет имя, email и возраст существующего пользователя по ID")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Данные пользователя успешно обновлены"),
            @ApiResponse(responseCode = "400", description = "Ошибка валидации данных",
                    content = @Content(schema = @Schema(implementation = ProblemDetail.class))),
            @ApiResponse(responseCode = "404", description = "Пользователь не найден",
                    content = @Content(schema = @Schema(implementation = ProblemDetail.class))),
            @ApiResponse(responseCode = "409", description = "Новый email уже занят другим пользователем",
                    content = @Content(schema = @Schema(implementation = ProblemDetail.class)))
    })
    @PutMapping("/{id}")
    public ResponseEntity<EntityModel<UserResponseDto>> updateUser(
            @Parameter(description = "Идентификатор пользователя", example = "1")
            @PathVariable @Positive(message = "ID должен быть положительным числом") Long id,
            @Valid @RequestBody UserRequestDto requestDto
    ) {
        UserResponseDto updatedUser = userService.updateUser(id, requestDto);
        return ResponseEntity.ok(assembler.toModel(updatedUser));
    }

    @Operation(summary = "Удалить пользователя", description = "Удаляет пользователя по ID и отправляет событие удаления в Kafka")
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "Пользователь успешно удален"),
            @ApiResponse(responseCode = "400", description = "Некорректный формат ID",
                    content = @Content(schema = @Schema(implementation = ProblemDetail.class))),
            @ApiResponse(responseCode = "404", description = "Пользователь не найден",
                    content = @Content(schema = @Schema(implementation = ProblemDetail.class)))
    })
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteUser(
            @Parameter(description = "Идентификатор пользователя", example = "1")
            @PathVariable @Positive(message = "ID должен быть положительным числом") Long id
    ) {
        userService.deleteUser(id);
        return ResponseEntity.noContent().build();
    }
}
