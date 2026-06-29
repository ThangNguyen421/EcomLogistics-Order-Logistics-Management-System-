package com.example.EcomLogistics.service;

import com.example.EcomLogistics.dto.ChangeRoleRequest;
import com.example.EcomLogistics.dto.UserDto;

import java.util.List;

public interface UserService {
    List<UserDto> getAllUsers();
    UserDto getUserById(Long id);
    UserDto changeUserRole(Long id, ChangeRoleRequest request);
    void deleteUser(Long id);
}
