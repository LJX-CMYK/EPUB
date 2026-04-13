package com.example.demo.service.impl;
import com.example.demo.entity.Record;
import com.example.demo.repository.RecordMapper;
import com.example.demo.service.RecordService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;
import java.util.Optional;
@Service
public class RecordServiceImpl implements RecordService
{
    private final RecordMapper recordMapper;
    public RecordServiceImpl(RecordMapper recordMapper) {
        this.recordMapper =recordMapper;
    }
    @Override
    @Transactional
    public Record registerRecord(Record record) {
        try {

            int result = recordMapper.insertRecord(record);
            if (result > 0)
            {
                System.out.println("记录添加成功 ");
                return record;
            }
            else
            {
                return null;
            }
        } catch (Exception e)
        {
            System.out.println("=== 添加记录时发生异常 ===");
            e.printStackTrace();
            throw new RuntimeException("添加阅读记录失败: " + e.getMessage(), e);
        }
    }
    @Transactional
    public void deleteRecordByBookname(List<String> bookname,String account)
    {
        System.out.println("bookname值"+bookname);
        System.out.println("account值"+account);
        recordMapper.deleteRecordByBookname(bookname,account);
    }
    public Optional<String> findChapterByAccountAndBookname(String account, String bookname)
    {
        return recordMapper.findChapterByAccountAndBookname(account,bookname);
    }
    public  List<String> findbooknameByAccount(String account)
    {
        return recordMapper.findbooknameByAccount(account);
    }
    @Transactional
    public  void deleteRecordByAccount (String account)
    {
        recordMapper.deleteRecordByAccount(account);
    }
    @Transactional
    public void UpdateChapterByAccountAndbookname(String account , String  chapter,String bookname)
    {
        recordMapper.UpdateChapterByAccountAndbookname(account,chapter,bookname);
    }
}
