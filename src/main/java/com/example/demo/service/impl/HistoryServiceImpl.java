package com.example.demo.service.impl;
import com.example.demo.entity.History;
import com.example.demo.repository.HistoryMapper;
import com.example.demo.service.HistoryService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;
import java.util.Optional;
@Service
public class HistoryServiceImpl implements HistoryService{
    private final HistoryMapper historyMapper;
    public HistoryServiceImpl(HistoryMapper historyMapper) {
        this.historyMapper =historyMapper;
    }
    @Override
    @Transactional
    public History registerHistory(History history)
    {
        try {
            if (historyMapper.existsByUserAndBookname(history.getUser(), history.getBookname()) > 0) {
                throw new RuntimeException("该书已存在");
            }
            historyMapper.insertHistory(history);
            return history;
        }
        catch (Exception e)
        {
            e.printStackTrace();
            throw e;
        }
    }
    @Transactional
    public void deleteHistoryByBooknameAndUser(String user, String bookname)
    {
        try
        {
            historyMapper.deleteHistoryByBooknameAndUser(user, bookname);
        }
        catch (Exception e)
        {
            System.out.println("=== 删除历史记录时发生异常 ===");
            e.printStackTrace();
            throw new RuntimeException("删除历史记录失败: " + e.getMessage(), e);
        }
    }
    public  Optional<String> findSaveByUserAndBookname(String user,String bookname)
    {
       return historyMapper.findSaveByUserAndBookname(user,bookname).map(History::getSave);
    }
    public  List<String> findbooknameByUser(String user)
    {
        return historyMapper.findbooknameByUser(user);
    }
    @Transactional
    public  void deleteHistoryByUser (String user)
    {
        historyMapper.deleteHistoryByUser(user);

    }

}
