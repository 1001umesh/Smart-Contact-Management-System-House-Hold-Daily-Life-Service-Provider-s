package com.scm.smartcontactmanagementsystem.service;

import com.scm.smartcontactmanagementsystem.model.User;
import com.scm.smartcontactmanagementsystem.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class UserServiceImpl implements UserService{
    @Autowired
    private UserRepository userRepo;
    @Override
    public void userSingUp(User u) {
        userRepo.save(u);

    }
    @Override
    public User userLogin(String email, String password) {
        return userRepo.findByEmailAndPassword(email,password);
    }

    @Override
    public User findUserById(int id) {
        return userRepo.findById(id).orElseThrow(()-> new RuntimeException("User not found with id:"+id));
    }

    @Override
    public User updateUser(User u) {
        return userRepo.save(u);
    }

    @Override
    public void deleteUser(int id) {
        userRepo.deleteById(id);

    }

    @Override
    public List<User> getAllUser() {
        return userRepo.findAll();
    }

    @Override
    public void saveUser(User user) {
        userRepo.save(user);

    }
}
