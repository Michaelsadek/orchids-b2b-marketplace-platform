package com.teleport.marketplace.dto;

import com.teleport.marketplace.entity.Role;
import lombok.*;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class UserDTO {
    private Long id;
    private String email;
    private String name;
    private Role role;
    private String avatar;
    private String phone;
    private boolean isActive;
    private boolean emailVerified;
    private Long companyId;
    private String companyName;
    private LocalDateTime createdAt;
}
