package com.ecommerce.user.service.impl;

import com.ecommerce.user.dto.AddressDto;
import com.ecommerce.user.dto.UserRequest;
import com.ecommerce.user.dto.UserResponse;
import com.ecommerce.user.exception.NotFoundException;
import com.ecommerce.user.model.entity.Address;
import com.ecommerce.user.model.entity.User;
import com.ecommerce.user.repository.UserRepository;
import com.ecommerce.user.service.KeyCloakAdminService;
import com.ecommerce.user.service.UserService;
import lombok.AllArgsConstructor;
import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@AllArgsConstructor
@Service
public class UserServiceImpl implements UserService {

    private UserRepository userRepository;

    private ModelMapper modelMapper;

    private KeyCloakAdminService keyCloakAdminService;

    @Override
    public List<UserResponse> getUsers() {
        List<User> users = userRepository.findAll();
        return users.stream()
                .map((this::mapToResponse))
                .collect(Collectors.toList());
    }

    @Override
    public UserResponse addUser(UserRequest userRequest) {
        String token = keyCloakAdminService.getAdminAccessToken();
        String userId = keyCloakAdminService.createUser(token, userRequest);

        User user = mapRequestToUser(userRequest);
        user.setKeycloakId(userId);

        keyCloakAdminService.assignRoleToUser(token, userId, "USER");

        User saved = userRepository.save(user);
        return mapToResponse(saved);
    }

    @Override
    public UserResponse getUserById(String id) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("User not found"));
        return mapToResponse(user);
    }

    @Override
    public UserResponse updateUser(String id, UserRequest userRequest) {
        String userId = getUserById(id).getId();
        userRequest.setId(userId);
        User user = userRepository.save(mapRequestToUser(userRequest));

        return mapToResponse(user);
    }

    private UserResponse mapToResponse(User user) {
        UserResponse response = new UserResponse();
        response.setId(String.valueOf(user.getId()));
        response.setKeycloakId(user.getKeycloakId());
        response.setFirstname(user.getFirstname());
        response.setLastname(user.getLastname());
        response.setEmail(user.getEmail());
        response.setPhone(user.getPhone());
        response.setAddress(modelMapper.map(user.getAddress(), AddressDto.class));
        response.setRole(user.getRole());
        return response;
    }

    private User mapRequestToUser(UserRequest userRequest) {
        User user = new User();
        if (userRequest.getId() != null) {
            user.setId(userRequest.getId());
            user.setKeycloakId(user.getKeycloakId());
        }
        user.setFirstname(userRequest.getFirstname());
        user.setLastname(userRequest.getLastname());
        user.setEmail(userRequest.getEmail());
        user.setPhone(userRequest.getPhone());
        user.setAddress(modelMapper.map(userRequest.getAddress(), Address.class));
        return user;
    }
}
