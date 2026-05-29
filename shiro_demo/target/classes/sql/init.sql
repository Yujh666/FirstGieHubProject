CREATE DATABASE IF NOT EXISTS shiro_demo DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

USE shiro_demo;

DROP TABLE IF EXISTS sys_user;
DROP TABLE IF EXISTS sys_role;
DROP TABLE IF EXISTS sys_user_role;

CREATE TABLE sys_user (
                          id INT PRIMARY KEY AUTO_INCREMENT COMMENT '用户ID',
                          username VARCHAR(50) NOT NULL UNIQUE COMMENT '用户名',
                          password VARCHAR(100) NOT NULL COMMENT '密码',
                          salt VARCHAR(100) COMMENT '盐值',
                          status INT DEFAULT 1 COMMENT '状态: 0-锁定, 1-正常',
                          create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
                          update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户表';

CREATE TABLE sys_role (
                          id INT PRIMARY KEY AUTO_INCREMENT COMMENT '角色ID',
                          role_name VARCHAR(50) NOT NULL UNIQUE COMMENT '角色名称',
                          description VARCHAR(200) COMMENT '角色描述',
                          create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='角色表';

CREATE TABLE sys_user_role (
                               id INT PRIMARY KEY AUTO_INCREMENT COMMENT '主键ID',
                               user_id INT NOT NULL COMMENT '用户ID',
                               role_id INT NOT NULL COMMENT '角色ID',
                               FOREIGN KEY (user_id) REFERENCES sys_user(id) ON DELETE CASCADE,
                               FOREIGN KEY (role_id) REFERENCES sys_role(id) ON DELETE CASCADE,
                               UNIQUE KEY uk_user_role (user_id, role_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户角色关联表';

INSERT INTO sys_user (username, password, salt, status) VALUES
                                                            ('admin', '123456', NULL, 1),
                                                            ('user', '123456', NULL, 1),
                                                            ('test', '123456', NULL, 1);

INSERT INTO sys_role (role_name, description) VALUES
                                                  ('admin', '管理员角色，拥有所有权限'),
                                                  ('user', '普通用户角色，拥有基本权限'),
                                                  ('guest', '游客角色，仅能登录查看');

INSERT INTO sys_user_role (user_id, role_id) VALUES
                                                 (1, 1),
                                                 (1, 2),
                                                 (2, 2),
                                                 (3, 3);
