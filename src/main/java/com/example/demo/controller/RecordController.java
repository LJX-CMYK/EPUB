package com.example.demo.controller;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import com.example.demo.entity.Record;
import com.example.demo.service.RecordService;
import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/api/record")
public class RecordController
{
    private final RecordService recordService;
    public RecordController (RecordService recordService){this.recordService=recordService;}
    @PostMapping
    public ResponseEntity<?> registerRecord(@RequestBody Record record)
    {
        try
        {
            Record savedRecord = recordService.registerRecord(record);

            return ResponseEntity.status(HttpStatus.CREATED).body(savedRecord);
        }
        catch (RuntimeException e)
        {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }
    @GetMapping("/bookname")
    public List<String> getBooknameByAccount(@RequestParam String account)
    {
        return recordService.findbooknameByAccount(account);
    }
    @GetMapping("/chapter")
    public ResponseEntity<?> getChapterByAccountAndBookname(@RequestParam String account, @RequestParam String bookname) {
        try {
            Optional<String> chapter = recordService.findChapterByAccountAndBookname(account, bookname);
            // 处理查询结果：存在则返回 200 + 数据，不存在则返回 204
            return chapter.map(ResponseEntity::ok)
                    .orElseGet(() -> ResponseEntity.noContent().build());
        } catch (Exception e) {
            // 捕获所有异常，返回 400 + 错误信息（避免 500）
            return ResponseEntity.badRequest().body("获取章节失败：" + e.getMessage());
        }
    }
    @DeleteMapping("/delete-record")
    public ResponseEntity<?>deleterecordByBooknameAndAccount (@RequestParam List<String> bookname,@RequestParam String account)
    {
        System.out.println("bookname值"+bookname);
        System.out.println("account值"+account);
        try
        {
            recordService.deleteRecordByBookname(bookname,account);
            return ResponseEntity.ok().build(); // 200: 成功删除[6](@ref)
        }
        catch (RuntimeException e)
        {
            return ResponseEntity.notFound().build(); // 404: 账号不存在[6](@ref)
        }
    }
    @DeleteMapping("/delete-user-record")
    public ResponseEntity<?>deleteRecordByAccount (@RequestParam String account)
    {
        try {
            recordService.deleteRecordByAccount(account);
            return ResponseEntity.noContent().build(); // 204: 成功删除[6](@ref)
        } catch (RuntimeException e) {
            return ResponseEntity.notFound().build(); // 404: 账号不存在[6](@ref)
        }
    }
    @PutMapping("/update-chapter")
    public ResponseEntity<?>UpdateChapterByAccountAndBookname (@RequestParam String account,@RequestParam String chapter,@RequestParam String bookname)
    {
        recordService.UpdateChapterByAccountAndbookname(account,chapter,bookname);
        return ResponseEntity.ok().build(); // 200: 成功[6
    }
}
