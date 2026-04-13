package com.example.demo.controller;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import com.example.demo.entity.PendingAdmin;
import com.example.demo.service.PendingAdminService;
import java.util.List;
import java.util.Map;
@RestController
@RequestMapping("/api/PendingAdmins")
public class  PendingAdminController
{
    private final PendingAdminService adminService;
    public PendingAdminController(PendingAdminService adminService) {this.adminService = adminService;}
    @PostMapping
    public ResponseEntity<?> registerAdmin(@RequestBody PendingAdmin user)
    {
        try
        {
            PendingAdmin savedAdmin = adminService.registerPendingAdmin(user);
            return ResponseEntity.status(HttpStatus.CREATED).body(savedAdmin);
        }
        catch (RuntimeException e)
        {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }
    @GetMapping("/check-admin")
    public ResponseEntity<?> checkAdminExist(@RequestParam String account)
    {
        boolean exists = adminService.checkAdminExist(account);
        return ResponseEntity.ok(Map.of("exists", exists));
    }
    @GetMapping("/check-password")
    public ResponseEntity<?> checkPasswordByAdmin(@RequestParam Map<String, String> credentials) {
        String account = credentials.get("account");
        String password = credentials.get("password");
        boolean isValid = adminService.checkPasswordByAdmin(account, password);
        return ResponseEntity.ok(Map.of("valid", isValid));
    }
    @GetMapping("/check-ifNull")
    public ResponseEntity<?> checkPasswordAndAdmin(@RequestParam Map<String, String> credentials)
    {
        if(credentials.get("account")==null||credentials.get("account").isBlank() ||credentials.get("password").isBlank()||credentials.get("password")==null)
        {
            return ResponseEntity.ok(Map.of("valids", false));
        }
        return ResponseEntity.ok(Map.of("valids", true));
    }
    @GetMapping
    public List<PendingAdmin> getAllImages()
    {
        return adminService.getAllPendingAdmins();
    }
    @DeleteMapping("/delete-user")
    public ResponseEntity<?>deleteUserByAdmin (@RequestParam String account)
    {
        try {
            adminService.deleteUserByAdmin(account);
            return ResponseEntity.noContent().build(); // 204: 成功删除
        } catch (RuntimeException e) {
            return ResponseEntity.notFound().build(); // 404: 账号不存在

        }
    }
    @PutMapping("/update-user")
    public ResponseEntity<?>UpdatePasswordByAdmin (@RequestParam String account,@RequestParam String password)
    {
        if(password.isBlank())
        {

            return ResponseEntity.notFound().build(); // 404: 更新失败

        }
        else
        {
            if(password.length()<6||password.length()>10)
            {
                return ResponseEntity.noContent().build(); // 204: 密码6~10
            }
            else
            {
                adminService.UpdatePasswordByAdmin(account, password);
                return ResponseEntity.ok().build(); // 200: 成功[6]
            }
        }
    }
}
