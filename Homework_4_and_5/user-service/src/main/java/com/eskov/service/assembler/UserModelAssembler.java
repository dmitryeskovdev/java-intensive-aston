package com.eskov.service.assembler;

import com.eskov.service.controller.UserController;
import com.eskov.service.dto.UserResponseDto;
import org.springframework.hateoas.CollectionModel;
import org.springframework.hateoas.EntityModel;
import org.springframework.hateoas.server.RepresentationModelAssembler;
import org.springframework.stereotype.Component;

import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.linkTo;
import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.methodOn;


@Component
public class UserModelAssembler implements RepresentationModelAssembler<UserResponseDto, EntityModel<UserResponseDto>> {

    @Override
    public EntityModel<UserResponseDto> toModel(UserResponseDto user) {
        return EntityModel.of(user,
                linkTo(methodOn(UserController.class).getUserById(user.id())).withSelfRel(),
                linkTo(methodOn(UserController.class).getUserByEmail(user.email())).withRel("by-email"),
                linkTo(methodOn(UserController.class).getAllUsers()).withRel("all-users"),
                linkTo(methodOn(UserController.class).updateUser(user.id(), null)).withRel("update"),
                linkTo(methodOn(UserController.class).deleteUser(user.id())).withRel("delete")
        );
    }

    @Override
    public CollectionModel<EntityModel<UserResponseDto>> toCollectionModel(Iterable<? extends UserResponseDto> entities) {
        CollectionModel<EntityModel<UserResponseDto>> collectionModel = RepresentationModelAssembler.super.toCollectionModel(entities);
        collectionModel.add(linkTo(methodOn(UserController.class).getAllUsers()).withSelfRel());
        return collectionModel;
    }
}
