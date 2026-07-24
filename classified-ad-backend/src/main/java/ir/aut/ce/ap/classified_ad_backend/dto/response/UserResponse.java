package ir.aut.ce.ap.classified_ad_backend.dto.response;

import ir.aut.ce.ap.classified_ad_backend.entity.enums.UserRoleEnum;
import ir.aut.ce.ap.classified_ad_backend.entity.enums.UserStatusEnum;

import java.time.LocalDateTime;

public class UserResponse {

    private Long id;
    private String fullName;
    private String userName;
    private String phone;
    private String email;
    private UserRoleEnum role;
    private UserStatusEnum status;
    private Double averageRating;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public UserResponse() {
    }

    public UserResponse(Long id, String fullName, String userName, String phone, String email,
                        UserRoleEnum role,
                        UserStatusEnum status, Double averageRating, LocalDateTime createdAt,
                        LocalDateTime updatedAt) {
        this.id = id;
        this.fullName = fullName;
        this.userName = userName;
        this.phone = phone;
        this.email = email;
        this.role = role;
        this.status = status;
        this.averageRating = averageRating;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getFullName() {
        return fullName;
    }

    public void setFullName(String fullName) {
        this.fullName = fullName;
    }

    public String getUserName() {
        return userName;
    }

    public void setUserName(String userName) {
        this.userName = userName;
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public UserRoleEnum getRole() {
        return role;
    }

    public void setRole(UserRoleEnum role) {
        this.role = role;
    }

    public UserStatusEnum getStatus() {
        return status;
    }

    public void setStatus(UserStatusEnum status) {
        this.status = status;
    }

    public Double getAverageRating() {
        return averageRating;
    }

    public void setAverageRating(Double averageRating) {
        this.averageRating = averageRating;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(LocalDateTime updatedAt) {
        this.updatedAt = updatedAt;
    }
}
