package com.scm.smartcontactmanagementsystem.service;

import com.scm.smartcontactmanagementsystem.model.User;

import java.util.List;

public interface UserService {
     void userSingUp(User u);
     User userLogin(String email,String password);
     User findUserById(int id);
     User updateUser(User u);
     void deleteUser(int id);
     List<User> getAllUser();
     void saveUser(User user);

}
