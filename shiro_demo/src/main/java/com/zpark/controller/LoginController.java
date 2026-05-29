package com.zpark.controller;

import org.apache.shiro.SecurityUtils;
import org.apache.shiro.authc.*;
import org.apache.shiro.subject.Subject;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;

import java.util.Set;

@Controller
public class LoginController {

    @GetMapping("/login")
    public String loginPage() {
        return "login";
    }

    @PostMapping("/doLogin")
    public String doLogin(@RequestParam String username,
                          @RequestParam String password,
                          Model model) {
        Subject subject = SecurityUtils.getSubject();

        try {
            UsernamePasswordToken token = new UsernamePasswordToken(username, password);
            subject.login(token);
            return "redirect:/index";
        } catch (UnknownAccountException e) {
            model.addAttribute("error", "用户名不存在!");
            return "login";
        } catch (IncorrectCredentialsException e) {
            model.addAttribute("error", "密码错误!");
            return "login";
        } catch (LockedAccountException e) {
            model.addAttribute("error", "账号已被锁定!");
            return "login";
        } catch (AuthenticationException e) {
            model.addAttribute("error", "登录失败: " + e.getMessage());
            return "login";
        }
    }

    @GetMapping("/index")
    public String index(Model model) {
        String username = (String) SecurityUtils.getSubject().getPrincipal();
        Subject subject = SecurityUtils.getSubject();
        
        boolean hasAdminRole = subject.hasRole("admin");
        boolean hasUserRole = subject.hasRole("user");
        boolean hasGuestRole = subject.hasRole("guest");
        
        model.addAttribute("username", username);
        model.addAttribute("isAdmin", hasAdminRole);
        model.addAttribute("isUser", hasUserRole);
        model.addAttribute("isGuest", hasGuestRole);
        
        return "index";
    }

    @GetMapping("/admin/dashboard")
    @ResponseBody
    public String adminDashboard() {
        return "欢迎管理员!这是管理后台页面。";
    }

    @GetMapping("/user/profile")
    @ResponseBody
    public String userProfile() {
        String username = (String) SecurityUtils.getSubject().getPrincipal();
        return "欢迎用户: " + username + "!这是用户个人中心。";
    }

    @GetMapping("/guest/welcome")
    @ResponseBody
    public String guestWelcome() {
        String username = (String) SecurityUtils.getSubject().getPrincipal();
        return "欢迎游客: " + username + "!您目前只有浏览权限，无法使用其他功能。";
    }

    @GetMapping("/logout")
    public String logout() {
        Subject subject = SecurityUtils.getSubject();
        if (subject != null) {
            subject.logout();
        }
        return "redirect:/login";
    }

    @GetMapping("/unauthorized")
    @ResponseBody
    public String unauthorized() {
        return "抱歉,您没有权限访问此页面!";
    }
}
