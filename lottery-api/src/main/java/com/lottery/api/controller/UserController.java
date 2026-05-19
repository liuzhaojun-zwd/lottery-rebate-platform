package com.lottery.api.controller;

import com.lottery.common.util.Result;
import com.lottery.domain.user.model.User;
import com.lottery.domain.user.repository.UserRepository;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/user")
public class UserController {

    private final UserRepository userRepository;

    public UserController(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @GetMapping("/{userId}")
    public Result<UserDTO> getUser(@PathVariable String userId) {
        return userRepository.findById(userId)
                .map(u -> Result.success(new UserDTO(u)))
                .orElse(Result.failure(404, "User not found"));
    }

    @PostMapping
    public Result<UserDTO> createUser(@RequestBody CreateUserRequest request) {
        User user = new User(request.userId(), request.nickname());
        user.setPhone(request.phone() != null ? request.phone() : "");
        userRepository.save(user);
        return Result.success(new UserDTO(user));
    }

    // ---- DTO ----
    public record CreateUserRequest(String userId, String nickname, String phone) {}
    public record UserDTO(String userId, String nickname, String phone, Integer status) {
        UserDTO(User u) {
            this(u.getUserId(), u.getNickname(), u.getPhone(), u.getStatus());
        }
    }
}