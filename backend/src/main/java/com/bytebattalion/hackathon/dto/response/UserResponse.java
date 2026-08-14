package com.bytebattalion.hackathon.dto.response;

import com.bytebattalion.hackathon.entity.User;
import com.bytebattalion.hackathon.enums.Role;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UserResponse {
    private Long id;
    private String name;
    private String email;
    private String collegeOrCompany;
    private String skills;
    private Role role;
    private LocalDateTime createdAt;

    public static UserResponse from(User user) {
        return UserResponse.builder()
                .id(user.getId())
                .name(user.getName())
                .email(user.getEmail())
                .collegeOrCompany(user.getCollegeOrCompany())
                .skills(user.getSkills())
                .role(user.getRole())
                .createdAt(user.getCreatedAt())
                .build();
    }
}
