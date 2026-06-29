package com.example.EcomLogistics.dto;

import com.example.EcomLogistics.model.Role;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class ChangeRoleRequest {
    @NotNull(message = "Role không được để trống")
    private Role role;
}
