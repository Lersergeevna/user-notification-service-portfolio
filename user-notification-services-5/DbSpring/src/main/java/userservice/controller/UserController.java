package userservice.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.hateoas.CollectionModel;
import org.springframework.hateoas.EntityModel;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import userservice.assembler.UserResponseModelAssembler;
import userservice.dto.ApiErrorResponse;
import userservice.dto.UserCreateRequest;
import userservice.dto.UserResponse;
import userservice.service.UserService;

/**
 * REST-контроллер для управления пользователями.
 */
@RestController
@RequestMapping("/api/users")
@Tag(
        name = "Пользователи",
        description = "Операции для управления пользователями"
)
public class UserController {
    private final UserService userService;
    private final UserResponseModelAssembler userResponseModelAssembler;

    public UserController(UserService userService,
                          UserResponseModelAssembler userResponseModelAssembler) {
        this.userService = userService;
        this.userResponseModelAssembler = userResponseModelAssembler;
    }

    @PostMapping(
            consumes = MediaType.APPLICATION_JSON_VALUE,
            produces = MediaType.APPLICATION_JSON_VALUE
    )
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(
            summary = "Создать пользователя",
            description = "Создаёт нового пользователя "
                    + "и возвращает его с HATEOAS-ссылками."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Пользователь создан"),
            @ApiResponse(
                    responseCode = "400",
                    description = "Некорректное тело запроса "
                            + "или дублирующийся e-mail",
                    content = @Content(schema = @Schema(implementation = ApiErrorResponse.class))
            )
    })
    public EntityModel<UserResponse> createUser(@Valid @RequestBody UserCreateRequest request) {
        return userResponseModelAssembler.toModel(userService.createUser(request));
    }

    @GetMapping(
            value = "/{id}",
            produces = MediaType.APPLICATION_JSON_VALUE
    )
    @Operation(
            summary = "Получить пользователя по id",
            description = "Возвращает пользователя по id с HATEOAS-ссылками."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Пользователь найден"),
            @ApiResponse(
                    responseCode = "400",
                    description = "Некорректный id пользователя",
                    content = @Content(schema = @Schema(implementation = ApiErrorResponse.class))
            ),
            @ApiResponse(
                    responseCode = "404",
                    description = "Пользователь не найден",
                    content = @Content(schema = @Schema(implementation = ApiErrorResponse.class))
            )
    })
    public EntityModel<UserResponse> getUserById(
            @Parameter(description = "Положительный id пользователя", example = "1")
            @PathVariable long id) {
        return userResponseModelAssembler.toModel(userService.getUserById(id));
    }

    @GetMapping(produces = MediaType.APPLICATION_JSON_VALUE)
    @Operation(
            summary = "Получить всех пользователей",
            description = "Возвращает всех пользователей. "
                    + "Каждый элемент содержит HATEOAS-ссылки."
    )
    @ApiResponse(responseCode = "200", description = "Список пользователей возвращён")
    public CollectionModel<EntityModel<UserResponse>> getAllUsers() {
        return userResponseModelAssembler.toCollectionModel(userService.getAllUsers());
    }

    @PutMapping(
            value = "/{id}",
            consumes = MediaType.APPLICATION_JSON_VALUE,
            produces = MediaType.APPLICATION_JSON_VALUE
    )
    @Operation(
            summary = "Обновить пользователя",
            description = "Обновляет данные пользователя "
                    + "и возвращает его с HATEOAS-ссылками."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Пользователь обновлён"),
            @ApiResponse(
                    responseCode = "400",
                    description = "Некорректный id, некорректное тело запроса "
                            + "или дублирующийся e-mail",
                    content = @Content(schema = @Schema(implementation = ApiErrorResponse.class))
            ),
            @ApiResponse(
                    responseCode = "404",
                    description = "Пользователь не найден",
                    content = @Content(schema = @Schema(implementation = ApiErrorResponse.class))
            )
    })
    public EntityModel<UserResponse> updateUser(
            @Parameter(description = "Положительный id пользователя", example = "1")
            @PathVariable long id,
            @Valid @RequestBody UserCreateRequest request) {
        return userResponseModelAssembler.toModel(userService.updateUser(id, request));
    }

    @DeleteMapping(
            value = "/{id}",
            produces = MediaType.APPLICATION_JSON_VALUE
    )
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(
            summary = "Удалить пользователя",
            description = "Удаляет пользователя по id."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "Пользователь удалён"),
            @ApiResponse(
                    responseCode = "400",
                    description = "Некорректный id пользователя",
                    content = @Content(schema = @Schema(implementation = ApiErrorResponse.class))
            ),
            @ApiResponse(
                    responseCode = "404",
                    description = "Пользователь не найден",
                    content = @Content(schema = @Schema(implementation = ApiErrorResponse.class))
            )
    })
    public void deleteUser(
            @Parameter(description = "Положительный id пользователя", example = "1")
            @PathVariable long id) {
        userService.deleteUser(id);
    }
}