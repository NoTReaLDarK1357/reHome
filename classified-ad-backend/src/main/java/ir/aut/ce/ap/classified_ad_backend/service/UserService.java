package ir.aut.ce.ap.classified_ad_backend.service;

import ir.aut.ce.ap.classified_ad_backend.dto.request.ChangePasswordRequest;
import ir.aut.ce.ap.classified_ad_backend.dto.request.LoginRequest;
import ir.aut.ce.ap.classified_ad_backend.dto.request.RegisterRequest;
import ir.aut.ce.ap.classified_ad_backend.dto.request.UpdateProfileRequest;
import ir.aut.ce.ap.classified_ad_backend.dto.response.UserResponse;

import java.util.List;

public interface UserService {

    UserResponse registerUser(RegisterRequest request);
    UserResponse loginUser(LoginRequest request);

    UserResponse getUserByUsername(String username);
    UserResponse getUserById(Long userId);

    UserResponse updateProfile(Long userId, UpdateProfileRequest request);

    void changePassword(Long userId, ChangePasswordRequest request);

    void blockUser(Long currentUserId, Long targetUserId);
    void unblockUser(Long currentUserId, Long targetUserId);
    List<UserResponse> getAllUsers(Long currentUserId);
    void deleteUser(Long currentUserId, Long targetUserId);

    void updateAverageRating(Long userId, Double averageRating);

}
