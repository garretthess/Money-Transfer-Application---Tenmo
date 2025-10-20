package com.techelevator.tenmo.Service;

import com.techelevator.tenmo.dao.UserDao;
import com.techelevator.tenmo.model.RegisterUserDto;
import com.techelevator.tenmo.model.User;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class UserServiceImpl implements UserService{
    private final UserDao userDao;

    public UserServiceImpl(UserDao userDao){
        this.userDao = userDao;
    }

    @Override
    public User getUserById(int id){
        return userDao.getUserById(id);
    }

    @Override
    public List<User> getAllUsers(){
        return userDao.getUsers();
    }

    @Override
    public User getUserByUsername(String username){
        return userDao.getUserByUsername(username);
    }

    @Override
    public User registerUser(RegisterUserDto newUser){
        return userDao.createUser(newUser);
    }
}
