package com.example.demo.service.impl;
import com.example.demo.entity.User;
import com.example.demo.repository.UserMapper;
import com.example.demo.service.UserService;
import com.github.houbb.sensitive.word.core.SensitiveWordHelper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;
import java.util.Optional;
@Service
public class UserServiceImpl implements UserService
{
    private final UserMapper userMapper;
    public UserServiceImpl(UserMapper userMapper)
    {
        this.userMapper = userMapper;
    }
    @Override
    @Transactional
    public User registerUser(User user)
    {
        String account = user.getAccount();
        String password = user.getPassword();
        if ((account != null) && account.matches(".*\\s+.*"))
        {
            throw new RuntimeException("账号不能包含空格！");
        }
        if (account.length()>12)
        {
            throw new RuntimeException("账号长度不能大于12！");
        }
        if ((password != null) && password.matches(".*\\s+.*"))
        {
            throw new RuntimeException("密码不能包含空格！");
        }
        if (password.length()>12||password.length()<6)
        {
            throw new RuntimeException("密码长度应为6--10位!");
        }
        if (userMapper.existsByAccount(user.getAccount()))
        {
            throw new RuntimeException("账号已存在！");
        }
            userMapper.insertUser(user);
        return user;
    }
    @Override
    public List<User> getAllUsers()
    {
        return userMapper.findAll();
    }
    public boolean checkAccountExist(String account)
    {
        return userMapper.existsByAccount(account);
    }
    public boolean checkPasswordByAccount(String account,String password)
    {
        Optional<User> user = userMapper.findByAccountAndPassword(account, password);
        return user.isPresent();
    }
    @Override
    public Optional<String> getusernameByaccount(String account)
    {
        return userMapper.findusernameByaccount(account);
    }
    @Transactional
    public  void deleteUserByAccount (String account)
    {
        userMapper.deleteUserByAccount(account);
    }
    @Transactional
    public void UpdatePasswordByAccount(String account , String  password)
    {
        userMapper.UpdatePasswordByAccount(account,password);
    }
    @Transactional
    public void UpdateUsernameByAccount(String account , String  username)
    {
        if (SensitiveWordHelper.contains(username))
        {
            System.out.println("包含敏感词: " + SensitiveWordHelper.findAll(username));
            throw new IllegalArgumentException("包含敏感词: ");
        }
        userMapper.UpdateUsernameByAccount(account,username);
    }
    @Transactional
    public void UpdateAvatarByAccount(String account , String  avatar)
    {
        userMapper.UpdateAvatarByAccount(account,avatar);
    }
    @Override
    public Optional<String> getAvatarByAccount(String account)
    {
        return userMapper.findAvatarByAccount(account);
    }
    @Transactional
    public void UpdateStatusByAccount(String account , String  status)
    {
        userMapper.UpdateStatusByAccount(account,status);
    }
    @Override
    public  Optional<String> getStatusByAccount(String account)
    {
        return userMapper.findStatusByAccount(account);
    }
}
