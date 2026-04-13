package com.example.demo.service;
import com.example.demo.entity.History;
import java.util.List;
import java.util.Optional;
public interface HistoryService {

    History registerHistory(History history);
   // List<History> getBooknameByUserAndSave(String user,String save);
    Optional<String> findSaveByUserAndBookname(String user,String bookname);
    List<String> findbooknameByUser(String user);
    void deleteHistoryByBooknameAndUser(String user,String bookname);
    void deleteHistoryByUser(String user);
}
