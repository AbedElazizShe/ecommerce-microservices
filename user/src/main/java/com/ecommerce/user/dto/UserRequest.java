package com.ecommerce.user.dto;

import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
public class UserRequest {
    private String id;
    private String username;
    private String firstname;
    private String lastname;
    private String password;
    private String email;
    private String phone;
    private AddressDto address;
}
