package com.example.demo.service;
import java.util.List;
import com.example.demo.entity.Admin;
public interface AdminService
{
    Admin registerAdmin(Admin admin);
    List<Admin> getAllAdmins();
    boolean checkAdminExist(String admin);
    boolean checkPasswordByAdmin(String admin,String password);
    void deleteUserByAdmin(String admin);
    void UpdatePasswordByAdmin(String admin , String  password);
}
