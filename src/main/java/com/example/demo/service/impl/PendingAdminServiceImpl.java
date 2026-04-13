package com.example.demo.service.impl;
import com.example.demo.entity.PendingAdmin;
import com.example.demo.repository.PendingAdminMapper;

import com.example.demo.service.PendingAdminService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;
import java.util.Optional;

@Service
public class PendingAdminServiceImpl implements PendingAdminService
{
    private final PendingAdminMapper pendingAdminMapper;
    public PendingAdminServiceImpl(PendingAdminMapper pendingAdminMapper)
    {
        this.pendingAdminMapper = pendingAdminMapper;
    }
    @Override
    @Transactional
    public PendingAdmin registerPendingAdmin(PendingAdmin user)
    {
        try {
            if (pendingAdminMapper.existsByAdmin(user.getAdmin())>0)
            {
                throw new RuntimeException("账号已存在");
            }
            pendingAdminMapper.insertPendingAdmin(user);
            return user;
        }
        catch (Exception e) {
            throw new RuntimeException("注册失败: " + e.getMessage(), e);
        }
    }

    @Override
    public List<PendingAdmin> getAllPendingAdmins()
    {
        return pendingAdminMapper.findAll();
    }
    public boolean checkAdminExist(String account)
    {
        return pendingAdminMapper.existsByAdmin(account)>0;
    }
    public boolean checkPasswordByAdmin(String account,String password)
    {
        Optional<PendingAdmin> admin = pendingAdminMapper.findByAdminAndPassword(account, password);
        return admin.isPresent();
    }

    @Transactional
    public  void deleteUserByAdmin (String account)
    {
        pendingAdminMapper.deleteUserByAdmin(account);

    }
    @Transactional
    public void UpdatePasswordByAdmin(String account , String  password)
    {
        pendingAdminMapper.UpdatePasswordByAdmin(account,password);

    }
}
