package com.example.demo.config;

import io.jsonwebtoken.*;

import java.util.Date;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class JwtUtils
{
private long time=7000*60*60*24;
private  String signature="admin";
    public String jwt(String account)
    {
        JwtBuilder jwtBuilder= Jwts.builder();
       String jwttoken=jwtBuilder
              .setHeaderParam("typ","JWT")
              .setHeaderParam("alg","HS256")
              .setSubject(account)
              .setExpiration(new Date(System.currentTimeMillis()+time))
              .setId(UUID.randomUUID().toString())
              .signWith(SignatureAlgorithm.HS256,signature)
              .compact();
return jwttoken;
    }
    public  Map<String, Object> parse(String token)
    {
        System.out.println(token);
        Map<String, Object> result = new HashMap<>();
        try {
            JwtParser jwtParser = Jwts.parser();
            Jws<Claims> headerClaimsJwt = jwtParser.setSigningKey(signature).parseClaimsJws(token);
            Claims claims = headerClaimsJwt.getBody();
            claims.getSubject();
            claims.getId();
            if (claims.getExpiration().before(new Date()))
            {

                result.put("valid", false);
                result.put("message", "令牌已过期");
                System.out.println("1");
                return result;

            }
            result.put("valid", true);
            result.put("account", claims.getSubject());
            result.put("message", "令牌合法");
            return result;
        }
        catch(SignatureException e)
        {
            result.put("valid", false);
            System.out.println("2");
            result.put("message", "令牌无效");
            return result;
            //return "令牌无效";
        }
        catch (ExpiredJwtException e)
        {
            System.out.println("3");
            result.put("valid", false);
            result.put("message", "令牌已过期");
            return result;
           // return "令牌已过期";
        }
        catch (MalformedJwtException e)
        {
            System.out.println("4");
            result.put("valid", false);
            result.put("message", "令牌格式错误");
            return result;
           // return "令牌格式错误";

        }
        catch (IllegalArgumentException e)
        {
            System.out.println("5");
            result.put("valid", false);
            result.put("message", "令牌为空或解析失败");
            return result;
           // return "令牌为空或解析失败";

        }
        catch (Exception e)
        {
            System.out.println("6");
            System.out.println("真实错误：" + e);
            result.put("valid", false);
            result.put("message", "令牌为空或解析失败");
            return result;
            //return "令牌为空或解析失败"; // 其他未知错误
        }
    }
}
