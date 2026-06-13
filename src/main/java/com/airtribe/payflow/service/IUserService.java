package com.airtribe.payflow.service;

import com.airtribe.payflow.entity.User;

import java.util.List;
import java.util.Optional;

public interface IUserService {
    User registerUser(User user);
    List<User> getAllUsers();
    Optional<User> getUserById(Long id);
    Optional<User> findByUpiId(String upiId);
    List<User> findUsersWithBalanceAbove(Double minBalance);
}
