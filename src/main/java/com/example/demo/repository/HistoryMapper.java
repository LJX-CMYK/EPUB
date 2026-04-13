package com.example.demo.repository;
import com.example.demo.entity.History;
import org.springframework.data.repository.query.Param;
import org.apache.ibatis.annotations.Mapper;
import java.util.List;
import java.util.Optional;
@Mapper
public interface HistoryMapper
{
    List<History> findAll();
    int insertHistory(History history);
    List<String> findbooknameByUser(@Param("user") String user);
    Optional<History> findSaveByUserAndBookname(@Param("user") String user, @Param("bookname") String bookname);
    int existsByUserAndBookname(@Param("user") String user, @Param("bookname") String bookname);
    int deleteHistoryByBooknameAndUser(String user,String bookname);
    int deleteHistoryByUser(@Param("user") String user);
}
