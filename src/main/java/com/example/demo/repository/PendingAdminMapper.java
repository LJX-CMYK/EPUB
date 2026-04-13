package com.example.demo.repository;
import com.example.demo.entity.PendingAdmin;
import org.springframework.data.repository.query.Param;
import org.apache.ibatis.annotations.Mapper;
import java.util.List;
import java.util.Optional;

@Mapper
public interface PendingAdminMapper
{
    List<PendingAdmin> findAll();
    int insertPendingAdmin(PendingAdmin pendingAdmin);
    Optional<PendingAdmin> findByAdminAndPassword(@Param("admin") String admin, @Param("password") String password);
   int existsByAdmin(@Param("admin") String admin);
    int deleteUserByAdmin(@Param("admin") String admin);
    int UpdatePasswordByAdmin(@Param("admin") String admin, @Param("password") String password);
}
