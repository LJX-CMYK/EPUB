package com.example.demo.service;
import com.example.demo.entity.Record;
import java.util.List;
import java.util.Optional;
public interface RecordService
{
    Record registerRecord(Record record);
    Optional<String> findChapterByAccountAndBookname(String account,String bookname);
    List<String> findbooknameByAccount(String account);
    void deleteRecordByBookname(List<String> bookname,String account);
    void deleteRecordByAccount(String account);
    void UpdateChapterByAccountAndbookname(String account , String chapter,String bookname);

}
