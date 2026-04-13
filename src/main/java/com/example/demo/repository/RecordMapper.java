package com.example.demo.repository;

import com.example.demo.entity.Record;
import org.apache.ibatis.annotations.Mapper;
import org.springframework.data.repository.query.Param;
import java.util.List;
import java.util.Optional;
@Mapper
public interface RecordMapper
{
  //  List<Record> findAll();
    int insertRecord(Record record);
    List<String> findbooknameByAccount(@Param("account") String account);
    Optional<String> findChapterByAccountAndBookname(@Param("account") String account, @Param("bookname") String bookname);
    int UpdateChapterByAccountAndbookname(@Param("account") String account, @Param("chapter") String chapter,@Param("bookname") String bookname);
    int deleteRecordByBookname(@Param("bookname")List<String> bookname,@Param("account") String account);
    int deleteRecordByAccount(@Param("account") String account);
}
