package Dto;

import Model.User;

public record UserResponse(
        String userId,
        String username,
        String email,
        String fullName,
        String phone,
        boolean active
) {
    public static UserResponse from(User user) {
        return new UserResponse(
                user.getUserId(),
                user.getUsername(),
                user.getEmail(),
                user.getFullName(),
                user.getPhone(),
                user.isActive());
    }
}
