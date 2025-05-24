package com.sierra.inventra.service;


import com.sierra.inventra.dto.UserDto;
import com.sierra.inventra.model.User;
import com.sierra.inventra.repo.UserRepo;
import org.modelmapper.ModelMapper;
import org.modelmapper.TypeToken;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class UserService {

    @Autowired
    private UserRepo userRepository;

    @Autowired
    private ModelMapper modelMapper;

    public String loginUser(String username, String password) {


        User user = userRepository.findByUsername(username);

        // Check if user is found
        if (user == null) {
            return "Invalid username or password";
        }

        if(user.getUsername().equals(username) && user.getPassword().equals(password)){
            return "success";
        }

        return "Invalid username or password";
    }

    public List<UserDto> getAllUsers() {
        List<User> userList = userRepository.findAll();
        return modelMapper.map(userList, new TypeToken<List<UserDto>>() {
        }.getType());
    }

    public UserDto addUser(UserDto userDto) {
        userRepository.save(modelMapper.map(userDto, User.class));
        return userDto;
    }

    public UserDto updateUser(UserDto userDto) {
        userRepository.save(modelMapper.map(userDto, User.class));
        return userDto;
    }

    public String deleteUser(String username, String password) {


        User user = userRepository.findByUsername(username);

        // Check if user is found
        if (user == null) {
            return "Couldn't not find user";
        }

        if(user.getUsername().equals(username) && user.getPassword().equals(password)){
            userRepository.delete(user); // Delete user from database
            return "Account Deleted Successfully!";
        }

        return "Invalid username or password";

    }

}
