package com.ecommerce.user.service;

import com.ecommerce.user.dto.UserRequest;

public interface KeyCloakAdminService {

    String getAdminAccessToken();

    String createUser(String token, UserRequest userRequest);

    void assignRoleToUser(String token, String userId, String roleName);
}
