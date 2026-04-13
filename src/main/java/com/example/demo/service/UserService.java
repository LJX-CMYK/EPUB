package com.example.demo.service;
import com.example.demo.entity.User;
import java.util.List;
import java.util.Optional;

public interface UserService {
  User registerUser(User user);
  List<User> getAllUsers();
 boolean checkAccountExist(String account);
 boolean checkPasswordByAccount(String account,String password);
 void deleteUserByAccount(String account);
 void UpdatePasswordByAccount(String account , String  password);
 Optional<String> getusernameByaccount(String account);
 void UpdateUsernameByAccount(String account , String  username);
 void UpdateAvatarByAccount(String account , String avatar);
 Optional<String> getAvatarByAccount(String account);
 void UpdateStatusByAccount(String account , String status);

 Optional<String> getStatusByAccount(String account);
}
