package com.example.demo.repository;

import com.example.demo.entity.User;
import org.apache.ibatis.annotations.Mapper;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;
@Mapper
public interface UserMapper
{
    List<User> findAll();
    int insertUser(@Param("user")User user);
    Optional<User> findByAccountAndPassword(@Param("account") String account, @Param("password") String password);
    boolean existsByAccount(@Param("account") String account);
    int deleteUserByAccount(@Param("account") String account);
    int UpdatePasswordByAccount(@Param("account") String account, @Param("password") String password);
    Optional<String> findusernameByaccount(@Param("account") String account);
    int UpdateUsernameByAccount(@Param("account") String account, @Param("username") String username);
    int UpdateAvatarByAccount(@Param("account") String account, @Param("avatar") String avatar);
    Optional<String> findAvatarByAccount(@Param("account") String account);
    int UpdateStatusByAccount(@Param("account") String account, @Param("status") String status);
    Optional<String> findStatusByAccount(@Param("account") String account);
}
