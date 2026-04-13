package com.example.demo.repository;
import com.example.demo.entity.Admin;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import java.util.List;

@Mapper
public interface AdminMapper
{
    Admin findByAdminAndPassword(@Param("admin") String admin, @Param("password") String password);
    int existsByAdmin(@Param("admin") String admin);  // 返回数量，>0则存在
    int deleteUserByAdmin(@Param("admin") String admin);
    int UpdatePasswordByAdmin(@Param("admin") String admin, @Param("password") String password);
    int insertAdmin(@Param("admin") Admin admin);
    List<Admin> findAll();
}