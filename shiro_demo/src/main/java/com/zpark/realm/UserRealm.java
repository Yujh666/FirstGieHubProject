package com.zpark.realm;

import com.zpark.entity.Role;
import com.zpark.entity.User;
import com.zpark.mapper.RoleMapper;
import com.zpark.mapper.UserMapper;
import org.apache.shiro.authc.*;
import org.apache.shiro.authz.AuthorizationInfo;
import org.apache.shiro.authz.SimpleAuthorizationInfo;
import org.apache.shiro.realm.AuthorizingRealm;
import org.apache.shiro.subject.PrincipalCollection;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.HashSet;
import java.util.Set;

public class UserRealm extends AuthorizingRealm {
    
    @Autowired
    private UserMapper userMapper;
    
    @Autowired
    private RoleMapper roleMapper;
    
    @Override
    protected AuthorizationInfo doGetAuthorizationInfo(PrincipalCollection principals) {
        String username = (String) principals.getPrimaryPrincipal();
        
        User user = userMapper.findByUsername(username);
        if (user == null) {
            return null;
        }
        
        SimpleAuthorizationInfo authorizationInfo = new SimpleAuthorizationInfo();
        
        Set<Role> roles = roleMapper.findRolesByUserId(user.getId());
        Set<String> roleNames = new HashSet<>();
        
        if (roles != null && !roles.isEmpty()) {
            for (Role role : roles) {
                roleNames.add(role.getRoleName());
            }
        }
        
        authorizationInfo.setRoles(roleNames);
        
        return authorizationInfo;
    }
    
    @Override
    protected AuthenticationInfo doGetAuthenticationInfo(AuthenticationToken token) throws AuthenticationException {
        String username = (String) token.getPrincipal();
        
        User user = userMapper.findByUsername(username);
        
        if (user == null) {
            throw new UnknownAccountException("用户名不存在!");
        }
        
        if (user.getStatus() != null && user.getStatus() == 0) {
            throw new LockedAccountException("账号已被锁定!");
        }
        
        return new SimpleAuthenticationInfo(
            user.getUsername(),
            user.getPassword(),
            getName()
        );
    }
}
