package ir.aut.ce.ap.classified_ad_backend.service;

import ir.aut.ce.ap.classified_ad_backend.dto.request.RegisterRequest;
import ir.aut.ce.ap.classified_ad_backend.dto.response.UserResponse;
import ir.aut.ce.ap.classified_ad_backend.entity.UserEntity;
import ir.aut.ce.ap.classified_ad_backend.entity.enums.UserRoleEnum;
import ir.aut.ce.ap.classified_ad_backend.entity.enums.UserStatusEnum;
import ir.aut.ce.ap.classified_ad_backend.exception.DuplicateException;
import ir.aut.ce.ap.classified_ad_backend.exception.ValidationException;
import ir.aut.ce.ap.classified_ad_backend.repository.UserRepository;
import ir.aut.ce.ap.classified_ad_backend.util.PasswordHasher;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class UserServiceImplTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private PasswordHasher passwordHasher;

    @InjectMocks
    private UserServiceImpl userService;

    private RegisterRequest validRequest;

    @BeforeEach
    void setUp() {
        validRequest = new RegisterRequest();
        validRequest.setFullName("Test User");
        validRequest.setUserName("testuser");
        validRequest.setPhone("09123456789");
        validRequest.setEmail("test@example.com");
        validRequest.setPassword("password123");
    }

    @Test
    void registerUser_Success() {
        // Mock repository checks
        when(userRepository.existsByUserNameAndStatusNot(anyString(), any())).thenReturn(false);
        when(userRepository.existsByPhoneAndStatusNot(anyString(), any())).thenReturn(false);
        when(userRepository.existsByEmailAndStatusNot(anyString(), any())).thenReturn(false);
        when(passwordHasher.hash(anyString())).thenReturn("hashed");
        when(userRepository.save(any(UserEntity.class))).thenAnswer(invocation -> {
            UserEntity user = invocation.getArgument(0);
            user.setId(1L);
            return user;
        });

        UserResponse response = userService.registerUser(validRequest);

        assertNotNull(response);
        assertEquals("testuser", response.getUserName());
        assertEquals("Test User", response.getFullName());
        verify(userRepository, times(1)).save(any(UserEntity.class));
    }

    @Test
    void registerUser_DuplicateUsername_ThrowsException() {
        when(userRepository.existsByUserNameAndStatusNot(validRequest.getUserName(), UserStatusEnum.DELETED))
                .thenReturn(true);

        assertThrows(DuplicateException.class, () -> userService.registerUser(validRequest));
    }

    @Test
    void registerUser_DuplicatePhone_ThrowsException() {
        when(userRepository.existsByUserNameAndStatusNot(anyString(), any())).thenReturn(false);
        when(userRepository.existsByPhoneAndStatusNot(validRequest.getPhone(), UserStatusEnum.DELETED))
                .thenReturn(true);

        assertThrows(DuplicateException.class, () -> userService.registerUser(validRequest));
    }

    @Test
    void loginUser_Success() {
        UserEntity user = new UserEntity();
        user.setId(1L);
        user.setUserName("testuser");
        user.setPassword("hashed");
        user.setStatus(UserStatusEnum.ACTIVE);

        when(userRepository.findByUserNameAndStatusNot("testuser", UserStatusEnum.DELETED))
                .thenReturn(Optional.of(user));
        when(passwordHasher.matches("password123", "hashed")).thenReturn(true);

        UserResponse response = userService.loginUser(new ir.aut.ce.ap.classified_ad_backend.dto.request.LoginRequest("testuser", "password123"));

        assertNotNull(response);
        assertEquals("testuser", response.getUserName());
    }

    @Test
    void loginUser_Blocked_ThrowsException() {
        UserEntity user = new UserEntity();
        user.setStatus(UserStatusEnum.BLOCKED);

        when(userRepository.findByUserNameAndStatusNot("blocked", UserStatusEnum.DELETED))
                .thenReturn(Optional.of(user));

        assertThrows(ir.aut.ce.ap.classified_ad_backend.exception.UnauthorizedException.class,
                () -> userService.loginUser(new ir.aut.ce.ap.classified_ad_backend.dto.request.LoginRequest("blocked", "pass")));
    }

    @Test
    void blockUser_AdminBlockRegularUser_Success() {
        Long adminId = 1L;
        Long targetId = 2L;

        UserEntity admin = new UserEntity();
        admin.setId(adminId);
        admin.setRole(UserRoleEnum.ADMIN);

        UserEntity target = new UserEntity();
        target.setId(targetId);
        target.setRole(UserRoleEnum.REGULAR);
        target.setStatus(UserStatusEnum.ACTIVE);

        when(userRepository.findById(adminId)).thenReturn(Optional.of(admin));
        when(userRepository.findById(targetId)).thenReturn(Optional.of(target));

        userService.blockUser(adminId, targetId);

        assertEquals(UserStatusEnum.BLOCKED, target.getStatus());
        verify(userRepository).save(target);
    }

    @Test
    void blockUser_AdminBlockAdmin_ThrowsException() {
        Long adminId = 1L;
        Long targetId = 2L;

        UserEntity admin = new UserEntity();
        admin.setId(adminId);
        admin.setRole(UserRoleEnum.ADMIN);

        UserEntity target = new UserEntity();
        target.setId(targetId);
        target.setRole(UserRoleEnum.ADMIN);

        when(userRepository.findById(adminId)).thenReturn(Optional.of(admin));
        when(userRepository.findById(targetId)).thenReturn(Optional.of(target));

        assertThrows(ir.aut.ce.ap.classified_ad_backend.exception.UnauthorizedException.class,
                () -> userService.blockUser(adminId, targetId));
    }

    @Test
    void deleteUser_AdminDeletesRegularUser_Success() {
        Long adminId = 1L;
        Long targetId = 2L;

        UserEntity admin = new UserEntity();
        admin.setId(adminId);
        admin.setRole(UserRoleEnum.ADMIN);

        UserEntity target = new UserEntity();
        target.setId(targetId);
        target.setRole(UserRoleEnum.REGULAR);
        target.setStatus(UserStatusEnum.ACTIVE);

        when(userRepository.findById(adminId)).thenReturn(Optional.of(admin));
        when(userRepository.findById(targetId)).thenReturn(Optional.of(target));

        userService.deleteUser(adminId, targetId);

        assertEquals(UserStatusEnum.DELETED, target.getStatus());
        verify(userRepository).save(target);
    }

    @Test
    void deleteUser_UserDeletesSelf_Success() {
        Long userId = 1L;

        UserEntity user = new UserEntity();
        user.setId(userId);
        user.setRole(UserRoleEnum.REGULAR);
        user.setStatus(UserStatusEnum.ACTIVE);

        when(userRepository.findById(userId)).thenReturn(Optional.of(user));

        userService.deleteUser(userId, userId);

        assertEquals(UserStatusEnum.DELETED, user.getStatus());
        verify(userRepository).save(user);
    }

    @Test
    void deleteUser_UserDeletesOther_ThrowsException() {
        Long currentId = 1L;
        Long targetId = 2L;

        UserEntity current = new UserEntity();
        current.setId(currentId);
        current.setRole(UserRoleEnum.REGULAR);

        UserEntity target = new UserEntity();
        target.setId(targetId);
        target.setRole(UserRoleEnum.REGULAR);

        when(userRepository.findById(currentId)).thenReturn(Optional.of(current));
        when(userRepository.findById(targetId)).thenReturn(Optional.of(target));

        assertThrows(ir.aut.ce.ap.classified_ad_backend.exception.UnauthorizedException.class,
                () -> userService.deleteUser(currentId, targetId));
    }
}