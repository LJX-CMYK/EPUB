package com.example.demo.controller;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import com.example.demo.entity.History;
import com.example.demo.service.HistoryService;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
@RestController
@RequestMapping("/api/history")
public class HistoryController
{
    private final HistoryService historyService;
    public HistoryController(HistoryService historyService) {this.historyService = historyService;}
    @PostMapping
    public ResponseEntity<?> registerHistory(@RequestBody History history)
    {
        try
        {
            History savedHistory = historyService.registerHistory(history);
            return ResponseEntity.status(HttpStatus.CREATED).body(savedHistory);
        }
        catch (RuntimeException e)
        {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }
    @GetMapping("/bookname")
    public List<String> getBooknameByUser(@RequestParam String user)
    {
        return historyService.findbooknameByUser(user);
    }
    @GetMapping("/save")
    public ResponseEntity<Map<String, Object>> getSaveByBookname(@RequestParam String user, @RequestParam String bookname)
    {
        Optional<String> save = historyService.findSaveByUserAndBookname(user, bookname);

        Map<String, Object> response = new HashMap<>();

        if (save.isPresent())
        {
            response.put("responseCode", 200);
            response.put("result", save.get());
            response.put("success", true);
            return ResponseEntity.ok(response);
        }
        else
        {
            response.put("responseCode", 404);
            response.put("message", "未找到记录");
            response.put("success", false);
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(response);
        }

    }
    @DeleteMapping("/delete-history")
    public ResponseEntity<?>deleteHistoryByBookname (@RequestParam String bookname,@RequestParam String user)
    {

        try
        {
            historyService.deleteHistoryByBooknameAndUser(user,bookname);
            return ResponseEntity.ok().body(Map.of(
                    "success", true,
                    "message", "删除成功"
            ));
        }
        catch (RuntimeException e)
        {
            System.out.println("删除失败: " + e.getMessage());
            return ResponseEntity.badRequest().body(Map.of(
                    "success", false,
                    "message", e.getMessage()
            ));
        }
    }
    @DeleteMapping("/delete-user-history")
    public ResponseEntity<?>deleteHistoryByUser (@RequestParam String user)
    {
        try {
            historyService.deleteHistoryByUser(user);
            return ResponseEntity.noContent().build(); // 204: 成功删除[6](@ref)
        } catch (RuntimeException e) {
            return ResponseEntity.notFound().build(); // 404: 账号不存在[6](@ref)
        }
    }
}
