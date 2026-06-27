package com.easylearning.trainingpack.service;

import com.easylearning.trainingpack.dto.UserDTO;
import java.util.List;
import java.util.Optional;

public interface UserService {
    
    UserDTO getUserById(Long userId);
    
    UserDTO getUserByUsername(String username);
    
    UserDTO getUserByEmail(String email);
    
    List<UserDTO> getAllActiveUsers();
    
    List<UserDTO> getAllActiveUsersExcept(Long userId);
    
    UserDTO createUser(UserDTO userDTO);
    
    UserDTO updateUser(Long userId, UserDTO userDTO);
    
    void deleteUser(Long userId);
    
    boolean userExists(Long userId);
}
