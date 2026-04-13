package com.example.demo.service;
import java.util.List;
import com.example.demo.entity.PendingAdmin;
public interface PendingAdminService
{
    PendingAdmin registerPendingAdmin(PendingAdmin admin);
    List<PendingAdmin> getAllPendingAdmins();
    boolean checkAdminExist(String admin);
    boolean checkPasswordByAdmin(String admin,String password);
    void deleteUserByAdmin(String admin);
    void UpdatePasswordByAdmin(String admin , String  password);
}
