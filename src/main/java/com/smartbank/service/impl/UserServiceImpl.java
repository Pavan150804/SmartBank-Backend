package com.smartbank.service.impl;

import com.smartbank.dto.AccountDto;
import com.smartbank.dto.UserDto;
import com.smartbank.dto.UserUpdateRequest;
import com.smartbank.entity.User;
import com.smartbank.exception.UserNotFoundException;
import com.smartbank.repository.UserRepository;
import com.smartbank.service.UserService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class UserServiceImpl implements UserService {

    private final UserRepository userRepository;

    public UserServiceImpl(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public UserDto getUserProfile(String email) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new UserNotFoundException("User not found with email: " + email));
        return mapToDto(user);
    }

    @Override
    @Transactional
    public UserDto updateUserProfile(String email, UserUpdateRequest request) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new UserNotFoundException("User not found with email: " + email));

        user.setFirstName(request.getFirstName().trim());
        user.setLastName(request.getLastName().trim());
        user.setPhone(request.getPhone().trim());

        User updatedUser = userRepository.save(user);
        return mapToDto(updatedUser);
    }

    private UserDto mapToDto(User user) {
    	
    	AccountDto accountDto = null;

    	if (user.getAccount() != null) {
    	    accountDto = new AccountDto();

    	    accountDto.setId(user.getAccount().getId());
    	    accountDto.setAccountNumber(user.getAccount().getAccountNumber());
    	    accountDto.setBalance(user.getAccount().getBalance());
    	    accountDto.setStatus(user.getAccount().getStatus().name());
    	    accountDto.setCreatedAt(user.getAccount().getCreatedAt());
    	    accountDto.setOwnerName(user.getFirstName() + " " + user.getLastName());
    	    accountDto.setOwnerEmail(user.getEmail());
    	}

    	UserDto userDto = new UserDto();

    	userDto.setId(user.getId());
    	userDto.setFirstName(user.getFirstName());
    	userDto.setLastName(user.getLastName());
    	userDto.setEmail(user.getEmail());
    	userDto.setPhone(user.getPhone());
    	userDto.setRole(user.getRole() != null ? user.getRole().getName() : null);
    	userDto.setCreatedAt(user.getCreatedAt());
    	userDto.setAccount(accountDto);

    	return userDto;
    }
}
