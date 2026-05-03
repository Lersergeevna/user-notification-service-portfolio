package userservice.assembler;

import org.springframework.hateoas.CollectionModel;
import org.springframework.hateoas.EntityModel;
import org.springframework.hateoas.server.RepresentationModelAssembler;
import org.springframework.stereotype.Component;
import userservice.controller.UserController;
import userservice.dto.UserResponse;

import java.util.List;

import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.linkTo;
import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.methodOn;

/**
 * Формирует HATEOAS-модель ответа с данными пользователя.
 */
@Component
public class UserResponseModelAssembler
        implements RepresentationModelAssembler<UserResponse, EntityModel<UserResponse>> {
    private static final String USERS_REL = "users";

    @Override
    public EntityModel<UserResponse> toModel(UserResponse user) {
        return EntityModel.of(
                user,
                linkTo(methodOn(UserController.class).getUserById(user.id())).withSelfRel(),
                linkTo(methodOn(UserController.class).getAllUsers()).withRel(USERS_REL)
        );
    }

    /**
     * Формирует HATEOAS-модель коллекции пользователей.
     *
     * @param users пользователи для ответа
     * @return коллекция пользователей с общей ссылкой на себя
     */
    public CollectionModel<EntityModel<UserResponse>> toCollectionModel(List<UserResponse> users) {
        List<EntityModel<UserResponse>> userModels = users.stream()
                .map(this::toModel)
                .toList();

        return CollectionModel.of(
                userModels,
                linkTo(methodOn(UserController.class).getAllUsers()).withSelfRel()
        );
    }
}
