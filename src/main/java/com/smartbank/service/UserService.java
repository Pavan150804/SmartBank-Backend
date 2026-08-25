package com.smartbank.service;

import com.smartbank.dto.UserDto;
import com.smartbank.dto.UserUpdateRequest;

public interface UserService {
    UserDto getUserProfile(String email);
    UserDto updateUserProfile(String email, UserUpdateRequest request);
}
