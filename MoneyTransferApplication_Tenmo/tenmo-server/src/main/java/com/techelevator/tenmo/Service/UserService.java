package com.techelevator.tenmo.Service;

import com.techelevator.tenmo.model.RegisterUserDto;
import com.techelevator.tenmo.model.User;

import java.util.List;

public interface UserService {

    User getUserById(int id);
    List<User> getAllUsers();
    User getUserByUsername(String username);
    User registerUser(RegisterUserDto newUser);
}
