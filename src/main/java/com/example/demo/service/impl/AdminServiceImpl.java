package com.example.demo.service.impl;
import com.example.demo.entity.Admin;
import com.example.demo.repository.AdminMapper;
import com.example.demo.service.AdminService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;
import java.util.Optional;

@Service
public class AdminServiceImpl implements AdminService
{
    private final AdminMapper adminMapper;
    public AdminServiceImpl(AdminMapper adminMapper)
    {
        this.adminMapper = adminMapper;
    }
    @Override
    @Transactional
    public Admin registerAdmin(Admin user)
    {

        if (adminMapper.existsByAdmin(user.getAdmin())>0)
        {
            throw new RuntimeException("账号已存在");
        }
        adminMapper.insertAdmin(user);
        return user;
    }
    @Override
    public List<Admin> getAllAdmins()
    {
        return adminMapper.findAll();
    }
    public boolean checkAdminExist(String account)
    {
        return adminMapper.existsByAdmin(account)>0;
    }
    public boolean checkPasswordByAdmin(String account,String password)
    {
      Admin admin = adminMapper.findByAdminAndPassword(account, password);
        return Optional.ofNullable(admin).isPresent();
    }

    @Transactional
    public  void deleteUserByAdmin (String account)
    {
        adminMapper.deleteUserByAdmin(account);

    }
    @Transactional
    public void UpdatePasswordByAdmin(String account , String  password)
    {
        adminMapper.UpdatePasswordByAdmin(account,password);

    }
}
