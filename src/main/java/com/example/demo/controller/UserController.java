package com.example.demo.controller;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.core.io.FileSystemResource;
import org.springframework.core.io.Resource;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import com.example.demo.entity.User;
import com.example.demo.service.UserService;
import java.io.IOException;
import java.io.UnsupportedEncodingException;
import java.net.URLConnection;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.TimeUnit;
import com.example.demo.config.JwtUtils;
@RestController
@RequestMapping("/api/users")
public class UserController {
    private final UserService userService;
    private final StringRedisTemplate redisTemplate; // Redis模板
    private final HttpServletRequest request; // 用于获取客户端IP
    public UserController(UserService userService, StringRedisTemplate redisTemplate, HttpServletRequest request) {
        this.userService = userService;
        this.redisTemplate = redisTemplate;
        this.request = request;
    }
    // 创建用户
    @PostMapping
    public ResponseEntity<?> registerUser(@RequestBody User user)
    {
        try {
            // 1. 获取客户端真实IP
            String clientIp = getClientIp();
            // 2. 定义限流key
            String limitKey = "register_limit:" + clientIp;
            // 3. 定义冷却时间（60秒内只能注册1次）
            long coolDownSeconds = 60;
            // 4. 检查是否在冷却期内
            String lastRegisterTime = redisTemplate.opsForValue().get(limitKey);
            if (lastRegisterTime != null)
            {
                return ResponseEntity.status(HttpStatus.TOO_MANY_REQUESTS)
                        .body("注册过于频繁，请" + coolDownSeconds + "秒后再试");
            }
            User savedUser = userService.registerUser(user);
            // 记录当前IP的注册时间，设置过期时间（冷却时间）
            redisTemplate.opsForValue().set(limitKey, String.valueOf(System.currentTimeMillis()),
                    coolDownSeconds, TimeUnit.SECONDS);
            return ResponseEntity.status(HttpStatus.CREATED).body(savedUser);
        }
        catch (RuntimeException e)
        {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }
    // 获取客户端真实IP
    private String getClientIp() {
        // 从代理头获取真实IP（适用于有反向代理的场景，如Nginx）
        String ip = request.getHeader("X-Forwarded-For");
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("X-Real-IP");
        }
        // 若仍未获取到，使用默认的远程地址
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getRemoteAddr();
        }
        // 处理多IP场景（X-Forwarded-For可能包含多个IP，取第一个）
        if (ip.contains(",")) {
            ip = ip.split(",")[0].trim();
        }
        return ip;
    }
    @GetMapping("/check-token")
    public Map<String, Object> checktoken(@RequestParam String token)
    {
        Map<String, Object> finalResult = new HashMap<>();
        JwtUtils jwtUtils=new JwtUtils();
        Map<String, Object> parseResult =jwtUtils.parse(token);
        if(!(boolean) parseResult.get("valid"))
        {
            finalResult.put("valid", false);
            finalResult.put("message", "令牌错误");
            return finalResult;
        }
        String account = parseResult.get("account").toString();
        String redisKey="account_token"+account;

        System.out.println("redisKey值"+redisKey);
        String redisToken = redisTemplate.opsForValue().get(redisKey);
        if (redisToken == null)
        {
            finalResult.put("valid", false);
            finalResult.put("message", "令牌已失效（用户已登出）");
            finalResult.put("account", account);
        }
        else if (!redisToken.equals(token))
        {
            // Redis 中的令牌和当前令牌不一致
            finalResult.put("valid", false);
            finalResult.put("message", "令牌无效（账号已在其他设备登录）");
            finalResult.put("account", account);
        }
        else
        {
            // JWT 合法 + Redis 令牌匹配
            finalResult.putAll(parseResult);
            finalResult.put("message", "令牌有效（已通过 Redis 验证）");
        }
        return finalResult;
    }
    @GetMapping("/check-account")
    public ResponseEntity<?> checkAccountExist(@RequestParam String account)
    {
        boolean exists = userService.checkAccountExist(account);
        return ResponseEntity.ok(Map.of("exists", exists));
    }
    @PostMapping("/check-password")
    public ResponseEntity<?> checkPasswordByAccount(@RequestParam Map<String, String> credentials)
    {
        // 1. 获取客户端真实IP
        String clientIp = getClientIp();
        // 2. 定义限流key
        String failKey = "fail_limit:" + clientIp;
        long failCount=redisTemplate.opsForValue().increment(failKey,1);
        if(failCount==1)
        {
            redisTemplate.expire(failKey,1,TimeUnit.MINUTES);
        }
         if(failCount>5)
        {
            return  ResponseEntity.status(429).body("密码错误次数过多,请稍后再试");
        }

        String account = credentials.get("account");
        String password = credentials.get("password");
        boolean isValid = userService.checkPasswordByAccount(account, password);
        if(isValid)
        {
            JwtUtils jwtUtils=new JwtUtils();
            String token=jwtUtils.jwt(account);
            redisTemplate.opsForValue().set("account_token"+account,token,7,TimeUnit.DAYS);
            redisTemplate.delete(failKey);
            return ResponseEntity.ok(Map.of("valid", isValid,"token",token));
        }
        else
        {
            return ResponseEntity.ok(Map.of("valid", isValid));
        }

    }
    @GetMapping("/check-ifNull")
    public ResponseEntity<?> checkPasswordAndAccount(@RequestParam Map<String, String> credentials)
    {
        if(credentials.get("account")==null||credentials.get("account").isBlank() ||credentials.get("password").isBlank()||credentials.get("password")==null)
        {
            return ResponseEntity.ok(Map.of("valids", false));
        }
        return ResponseEntity.ok(Map.of("valids", true));
    }
    @GetMapping
    public List<User> getAllUsers()
    {
        return userService.getAllUsers();
    }
    @DeleteMapping("/delete-user")
    public ResponseEntity<?>deleteUserByAccount (@RequestParam String account)
    {
        if(userService.checkAccountExist(account))
        {
            userService.deleteUserByAccount(account);
            return ResponseEntity.noContent().build(); // 204: 成功删除
        }
        return ResponseEntity.notFound().build(); // 404: 账号不存在
    }
    @GetMapping("/username")
    public Optional<String> getUsernameByAccount(@RequestParam String account)
    {
        return  userService.getusernameByaccount(account);
    }
    @PutMapping("/update-password")
    public ResponseEntity<?>UpdatePasswordByAccount (@RequestParam String account,@RequestParam String password)
    {
        if(password.isBlank()||password.isEmpty())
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
                userService.UpdatePasswordByAccount(account, password);
                return ResponseEntity.ok().build(); // 200: 成功[6]
            }
        }
    }
    @PutMapping("/update-avatar")
    public ResponseEntity<?>UpdateAvatarByAccount (@RequestParam String account,@RequestParam String avatar)
    {

        userService.UpdateAvatarByAccount(account, avatar);
        return ResponseEntity.ok().build(); // 200: 成功[6

    }
    @PutMapping("/update-username")
    public ResponseEntity<?>UpdateUsernameByAccount (@RequestParam String account, @RequestParam String username)
    {
        if(username.isBlank()|| username.isEmpty())
        {
            return ResponseEntity.notFound().build(); // 404: 更新失败
        }
        else
        {
            if(username.length()<2||username.length()>15)
            {
                return ResponseEntity.noContent().build(); // 204: 密码6~10
            }
            else
            {
                try {
                    userService.UpdateUsernameByAccount(account, username);
                    return ResponseEntity.ok().build(); // 成功返回200
                } catch (IllegalArgumentException e) {
                    return ResponseEntity.badRequest().body(e.getMessage()); // 敏感词返回400
                }

            }
        }
    }
    @PostMapping("/saveavatar")
    public ResponseEntity<String> saveBinaryFile(@RequestBody byte[] fileData, @RequestParam String fileName)
    {

        // 1. 配置存储路径（E盘根目录）
        String baseDir = "E:\\novel\\Avatar";
        Path dirPath = Paths.get(baseDir);

        try {
            // 2. 确保目录存在
            if (!Files.exists(dirPath)) {
                Files.createDirectories(dirPath);
            }

            // 3. 构建完整文件路径
            Path filePath = dirPath.resolve(fileName);

            // 4. 写入二进制数据到文件
            Files.write(filePath, fileData);

            // 5. 返回成功响应
            return ResponseEntity.ok("文件保存成功: " + filePath.toString());
        }
        catch (IOException e)
        {
            e.printStackTrace();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("文件保存失败: " + e.getMessage());
        }
    }
    @GetMapping("/avatar")//图片路径
    public Optional<String> getAvatarByAccount(@RequestParam String account)
    {
        return userService.getAvatarByAccount(account);
    }
    @GetMapping("/avatarimage")//返回图片二进制
    public ResponseEntity<Resource> getAvatarImage(@RequestParam String url) {
        try {
            // 1. URL解码路径参数（解决特殊字符和编码问题）[9,10](@ref)
            String imageurl= "E:\\novel\\Avatar\\" +url;
            String decodedUrl = URLDecoder.decode(imageurl, StandardCharsets.UTF_8.name());
            // 2. 移除路径开头的非法字符（如?）[1,5](@ref)
            String cleanUrl = decodedUrl.replaceFirst("^[?]+", "");
            // 3. 转换为标准Path对象（兼容JAR环境）[5,8](@ref)
            Path filePath = Paths.get(cleanUrl).normalize();
            Resource resource = new FileSystemResource(filePath);

            // 4. 校验文件是否存在
            if (!resource.exists()) {
                return ResponseEntity.notFound().build();
            }

            // 5. 动态检测MIME类型并返回
            String filename = filePath.getFileName().toString();
            String mimeType = URLConnection.guessContentTypeFromName(filename);
            return ResponseEntity.ok()
                    .contentType(MediaType.parseMediaType(mimeType))
                    .body(resource);

        } catch (UnsupportedEncodingException e) {
            return ResponseEntity.badRequest().body(null); // 编码异常处理
        } catch (Exception e) {
            return ResponseEntity.internalServerError().build(); // 其他异常
        }
    }
    @PutMapping("/update-status")
    public ResponseEntity<?>UpdateStatusByAccount (@RequestParam String account,@RequestParam String status)
    {

        userService.UpdateStatusByAccount(account, status);
        return ResponseEntity.ok().build(); // 200: 成功[6

    }
    @GetMapping("/status")
    public Optional<String> GetStatusByAccount(@RequestParam String account)
    {
        return userService.getStatusByAccount(account);
    }
}