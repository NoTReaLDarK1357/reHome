package ir.aut.ce.ap.classified_ad_backend.service;

import ir.aut.ce.ap.classified_ad_backend.dto.request.ChangePasswordRequest;
import ir.aut.ce.ap.classified_ad_backend.dto.request.LoginRequest;
import ir.aut.ce.ap.classified_ad_backend.dto.request.RegisterRequest;
import ir.aut.ce.ap.classified_ad_backend.dto.request.UpdateProfileRequest;
import ir.aut.ce.ap.classified_ad_backend.dto.response.UserResponse;
import ir.aut.ce.ap.classified_ad_backend.entity.UserEntity;
import ir.aut.ce.ap.classified_ad_backend.entity.enums.UserRoleEnum;
import ir.aut.ce.ap.classified_ad_backend.entity.enums.UserStatusEnum;
import ir.aut.ce.ap.classified_ad_backend.exception.DuplicateException;
import ir.aut.ce.ap.classified_ad_backend.exception.UnauthorizedException;
import ir.aut.ce.ap.classified_ad_backend.exception.ValidationException;
import ir.aut.ce.ap.classified_ad_backend.repository.UserRepository;
import ir.aut.ce.ap.classified_ad_backend.util.PasswordHasher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class UserServiceImpl implements UserService {

    private final UserRepository userRepository;
    private final PasswordHasher passwordHasher;

    public UserServiceImpl(UserRepository userRepository, PasswordHasher passwordHasher) {
        this.userRepository = userRepository;
        this.passwordHasher = passwordHasher;
    }

    @Override
    @Transactional
    public UserResponse registerUser(RegisterRequest request) {
        // بررسی یکتایی نام کاربری، شماره تماس و ایمیل
        if (userRepository.existsByUserNameAndStatusNot(request.getUserName(), UserStatusEnum.DELETED)) {
            throw new DuplicateException("User already exists");
        }
        if (userRepository.existsByPhoneAndStatusNot(request.getPhone(), UserStatusEnum.DELETED)) {
            throw new DuplicateException("Phone number already exists");
        }
        if (userRepository.existsByEmailAndStatusNot(request.getEmail(), UserStatusEnum.DELETED)) {
            throw new DuplicateException("Email already exists");
        }

        UserEntity user = convertToEntity(request);
        user.setPassword(passwordHasher.hash(request.getPassword()));
        UserEntity savedUser = userRepository.save(user);

        return convertToResponse(savedUser);
    }

    @Override
    @Transactional(readOnly = true)
    public UserResponse loginUser(LoginRequest request) {
        UserEntity user = userRepository.findByUserNameAndStatusNot(request.getUserName(), UserStatusEnum.DELETED)
                .orElseThrow(() -> new ValidationException("Username or password is incorrect"));

        if (!passwordHasher.matches(request.getPassword(), user.getPassword())) {
            throw new ValidationException("Username or password is incorrect");
        }

        if (user.getStatus() == UserStatusEnum.BLOCKED) {
            throw new UnauthorizedException("Your account has been blocked.");
        }

        return convertToResponse(user);
    }

    @Override
    @Transactional(readOnly = true)
    public UserResponse getUserByUsername(String username) {
        UserEntity entity = userRepository.findByUserNameAndStatusNot(username, UserStatusEnum.DELETED)
                .orElseThrow(() -> new ValidationException("Username is incorrect"));
        return convertToResponse(entity);
    }

    @Override
    @Transactional(readOnly = true)
    public UserResponse getUserById(Long userId) {
        UserEntity entity = userRepository.findById(userId)
                .orElseThrow(() -> new ValidationException("User not found"));
        if (entity.getStatus() == UserStatusEnum.DELETED) {
            throw new ValidationException("User not found");
        }
        return convertToResponse(entity);
    }

    @Override
    @Transactional
    public UserResponse updateProfile(Long userId, UpdateProfileRequest request) {
        UserEntity user = userRepository.findById(userId)
                .orElseThrow(() -> new ValidationException("User not found"));
        validateNotDeleted(user);

        if (request.getFullName() != null && !request.getFullName().trim().isEmpty()) {
            user.setFullName(request.getFullName().trim());
        }

        if (request.getEmail() != null && !request.getEmail().trim().isEmpty()) {
            String newEmail = request.getEmail().trim();

            // بررسی یکتایی ایمیل (به جز خود کاربر)
            boolean emailTaken = userRepository.findByEmailAndStatusNot(newEmail, UserStatusEnum.DELETED)
                    .filter(existing -> !existing.getId().equals(user.getId()))
                    .isPresent();

            if (emailTaken) {
                throw new DuplicateException("Email already exists");
            }

            user.setEmail(newEmail);
        }

        UserEntity updatedUser = userRepository.save(user);
        return convertToResponse(updatedUser);
    }

    @Override
    @Transactional
    public void changePassword(Long userId, ChangePasswordRequest request) {
        UserEntity user = userRepository.findById(userId)
                .orElseThrow(() -> new ValidationException("User not found"));
        validateNotDeleted(user);

        if (!passwordHasher.matches(request.getOldPassword(), user.getPassword())) {
            throw new ValidationException("Current password is incorrect");
        }
        if (passwordHasher.matches(request.getNewPassword(), user.getPassword())) {
            throw new ValidationException("New password must be different from current password");
        }

        user.setPassword(passwordHasher.hash(request.getNewPassword()));
        userRepository.save(user);
    }

    @Override
    @Transactional
    public void blockUser(Long currentUserId, Long targetUserId) {
        validateAdmin(currentUserId);

        UserEntity targetUser = userRepository.findById(targetUserId)
                .orElseThrow(() -> new ValidationException("User not found"));
        validateNotDeleted(targetUser);

        if (targetUser.getRole() == UserRoleEnum.ADMIN) {
            throw new UnauthorizedException("Cannot block another admin");
        }

        targetUser.setStatus(UserStatusEnum.BLOCKED);
        userRepository.save(targetUser);
    }

    @Override
    @Transactional
    public void unblockUser(Long currentUserId, Long targetUserId) {
        validateAdmin(currentUserId);

        UserEntity targetUser = userRepository.findById(targetUserId)
                .orElseThrow(() -> new ValidationException("User not found"));
        validateNotDeleted(targetUser);

        targetUser.setStatus(UserStatusEnum.ACTIVE);
        userRepository.save(targetUser);
    }

    @Override
    @Transactional(readOnly = true)
    public List<UserResponse> getAllUsers(Long currentUserId) {
        validateAdmin(currentUserId);
        return userRepository.findAllByStatusNot(UserStatusEnum.DELETED).stream()
                .map(this::convertToResponse)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional
    public void deleteUser(Long currentUserId, Long targetUserId) {
        UserEntity currentUser = userRepository.findById(currentUserId)
                .orElseThrow(() -> new ValidationException("Current user not found"));

        UserEntity targetUser = userRepository.findById(targetUserId)
                .orElseThrow(() -> new ValidationException("Target user not found"));

        validateNotDeleted(currentUser);
        validateNotDeleted(targetUser);

        boolean isAdmin = currentUser.getRole() == UserRoleEnum.ADMIN;
        boolean isSelf = currentUserId.equals(targetUserId);

        if (isAdmin) {
            if (!isSelf && targetUser.getRole() == UserRoleEnum.ADMIN) {
                throw new UnauthorizedException("Admin cannot delete another admin");
            }
        } else {
            if (!isSelf) {
                throw new UnauthorizedException("You can only delete your own account");
            }
        }

        targetUser.setStatus(UserStatusEnum.DELETED);
        userRepository.save(targetUser);
    }

    @Override
    @Transactional
    public void updateAverageRating(Long userId, Double averageRating) {
        UserEntity user = userRepository.findById(userId)
                .orElseThrow(() -> new ValidationException("User not found"));
        user.setAverageRating(averageRating);
        userRepository.save(user);
    }

    // ==================== Private Helper Methods ====================

    private void validateNotDeleted(UserEntity user) {
        if (user.getStatus() == UserStatusEnum.DELETED) {
            throw new ValidationException("This account has been deleted");
        }
    }

    private void validateAdmin(Long userId) {
        UserEntity user = userRepository.findById(userId)
                .orElseThrow(() -> new ValidationException("User not found"));

        validateNotDeleted(user);

        if (user.getRole() != UserRoleEnum.ADMIN) {
            throw new UnauthorizedException("Only administrators can perform this action");
        }
    }

    private UserEntity convertToEntity(RegisterRequest request) {
        UserEntity user = new UserEntity();
        user.setFullName(request.getFullName());
        user.setUserName(request.getUserName());
        user.setPhone(request.getPhone());
        user.setEmail(request.getEmail());
        user.setRole(UserRoleEnum.REGULAR);
        user.setStatus(UserStatusEnum.ACTIVE);
        // password is set separately in registerUser
        return user;
    }

    private UserResponse convertToResponse(UserEntity entity) {
        UserResponse user = new UserResponse();
        user.setId(entity.getId());
        user.setFullName(entity.getFullName());
        user.setUserName(entity.getUserName());
        user.setPhone(entity.getPhone());
        user.setEmail(entity.getEmail());
        user.setRole(entity.getRole());
        user.setStatus(entity.getStatus());
        user.setCreatedAt(entity.getCreatedAt());
        user.setAverageRating(entity.getAverageRating());
        return user;
    }
}