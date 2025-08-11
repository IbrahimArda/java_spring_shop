package com.ibardo.spring_shop.service.user;

import com.ibardo.spring_shop.dto.UserDto;
import com.ibardo.spring_shop.model.User;
import com.ibardo.spring_shop.request.CreateUserRequest;
import com.ibardo.spring_shop.request.UserUpdateRequest;

public interface IUserService {

    User getUserById(Long userId);
    User createUser(CreateUserRequest request);

    User updateUser(UserUpdateRequest request, Long userId);

    void deleteUser(Long userId);

    UserDto convertToDto(User user);

    User getAuthenticatedUser();
}
