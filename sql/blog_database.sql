-- ==========================================
-- 博客系统数据库设计
-- 创建时间: 2026-01-05
-- 基于 spring-headline-part 项目架构
-- ==========================================

-- 创建数据库
CREATE DATABASE IF NOT EXISTS blog_db CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE blog_db;

-- ==========================================
-- 1. 用户表 (blog_user)
-- ==========================================
DROP TABLE IF EXISTS blog_user;
CREATE TABLE blog_user (
    uid INT AUTO_INCREMENT PRIMARY KEY COMMENT '用户ID',
    username VARCHAR(50) NOT NULL UNIQUE COMMENT '登录账号',
    user_pwd VARCHAR(100) NOT NULL COMMENT '登录密码(MD5加密)',
    nick_name VARCHAR(50) NOT NULL COMMENT '用户昵称',
    email VARCHAR(100) COMMENT '邮箱',
    avatar VARCHAR(255) DEFAULT '/default-avatar.png' COMMENT '头像路径',
    gender TINYINT DEFAULT 0 COMMENT '性别: 0-保密, 1-男, 2-女',
    introduction VARCHAR(200) COMMENT '个人简介',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '注册时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    version INT DEFAULT 1 COMMENT '乐观锁版本号',
    is_deleted TINYINT DEFAULT 0 COMMENT '逻辑删除: 0-未删除, 1-已删除',
    INDEX idx_username(username),
    INDEX idx_create_time(create_time)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户表';

-- ==========================================
-- 2. 分类表 (blog_category)
-- ==========================================
DROP TABLE IF EXISTS blog_category;
CREATE TABLE blog_category (
    cid INT AUTO_INCREMENT PRIMARY KEY COMMENT '分类ID',
    category_name VARCHAR(50) NOT NULL UNIQUE COMMENT '分类名称',
    description VARCHAR(200) COMMENT '分类描述',
    sort_order INT DEFAULT 0 COMMENT '排序权重',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    version INT DEFAULT 1 COMMENT '乐观锁版本号',
    is_deleted TINYINT DEFAULT 0 COMMENT '逻辑删除: 0-未删除, 1-已删除',
    INDEX idx_sort_order(sort_order)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='分类表';

-- ==========================================
-- 3. 标签表 (blog_tag)
-- ==========================================
DROP TABLE IF EXISTS blog_tag;
CREATE TABLE blog_tag (
    tid INT AUTO_INCREMENT PRIMARY KEY COMMENT '标签ID',
    tag_name VARCHAR(30) NOT NULL UNIQUE COMMENT '标签名称',
    tag_color VARCHAR(20) DEFAULT '#409EFF' COMMENT '标签颜色(十六进制)',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    version INT DEFAULT 1 COMMENT '乐观锁版本号',
    is_deleted TINYINT DEFAULT 0 COMMENT '逻辑删除: 0-未删除, 1-已删除',
    INDEX idx_tag_name(tag_name)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='标签表';

-- ==========================================
-- 4. 文章表 (blog_article)
-- ==========================================
DROP TABLE IF EXISTS blog_article;
CREATE TABLE blog_article (
    aid INT AUTO_INCREMENT PRIMARY KEY COMMENT '文章ID',
    title VARCHAR(100) NOT NULL COMMENT '文章标题',
    summary VARCHAR(300) COMMENT '文章摘要',
    content TEXT NOT NULL COMMENT '文章内容(Markdown格式)',
    cover_image VARCHAR(255) COMMENT '封面图片路径',
    category_id INT NOT NULL COMMENT '所属分类ID',
    author_id INT NOT NULL COMMENT '作者ID',
    view_count INT DEFAULT 0 COMMENT '浏览量',
    like_count INT DEFAULT 0 COMMENT '点赞数',
    comment_count INT DEFAULT 0 COMMENT '评论数',
    is_top TINYINT DEFAULT 0 COMMENT '是否置顶: 0-否, 1-是',
    status TINYINT DEFAULT 1 COMMENT '发布状态: 0-草稿, 1-已发布, 2-已下架',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    publish_time DATETIME COMMENT '发布时间',
    version INT DEFAULT 1 COMMENT '乐观锁版本号',
    is_deleted TINYINT DEFAULT 0 COMMENT '逻辑删除: 0-未删除, 1-已删除',
    INDEX idx_category_id(category_id),
    INDEX idx_author_id(author_id),
    INDEX idx_status(status),
    INDEX idx_create_time(create_time),
    INDEX idx_view_count(view_count),
    FOREIGN KEY (category_id) REFERENCES blog_category(cid),
    FOREIGN KEY (author_id) REFERENCES blog_user(uid)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='文章表';

-- ==========================================
-- 5. 文章-标签关联表 (blog_article_tag)
-- ==========================================
DROP TABLE IF EXISTS blog_article_tag;
CREATE TABLE blog_article_tag (
    id INT AUTO_INCREMENT PRIMARY KEY COMMENT '关联ID',
    article_id INT NOT NULL COMMENT '文章ID',
    tag_id INT NOT NULL COMMENT '标签ID',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    UNIQUE KEY uk_article_tag(article_id, tag_id),
    INDEX idx_article_id(article_id),
    INDEX idx_tag_id(tag_id),
    FOREIGN KEY (article_id) REFERENCES blog_article(aid) ON DELETE CASCADE,
    FOREIGN KEY (tag_id) REFERENCES blog_tag(tid) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='文章-标签关联表';

-- ==========================================
-- 6. 评论表 (blog_comment)
-- ==========================================
DROP TABLE IF EXISTS blog_comment;
CREATE TABLE blog_comment (
    coid INT AUTO_INCREMENT PRIMARY KEY COMMENT '评论ID',
    article_id INT NOT NULL COMMENT '文章ID',
    user_id INT NOT NULL COMMENT '评论用户ID',
    parent_id INT DEFAULT 0 COMMENT '父评论ID(0表示一级评论)',
    content VARCHAR(500) NOT NULL COMMENT '评论内容',
    like_count INT DEFAULT 0 COMMENT '点赞数',
    status TINYINT DEFAULT 1 COMMENT '审核状态: 0-待审核, 1-已通过, 2-已拒绝',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '评论时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    version INT DEFAULT 1 COMMENT '乐观锁版本号',
    is_deleted TINYINT DEFAULT 0 COMMENT '逻辑删除: 0-未删除, 1-已删除',
    INDEX idx_article_id(article_id),
    INDEX idx_user_id(user_id),
    INDEX idx_parent_id(parent_id),
    INDEX idx_create_time(create_time),
    FOREIGN KEY (article_id) REFERENCES blog_article(aid) ON DELETE CASCADE,
    FOREIGN KEY (user_id) REFERENCES blog_user(uid)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='评论表';

-- ==========================================
-- 7. 用户点赞记录表 (blog_user_like)
-- ==========================================
DROP TABLE IF EXISTS blog_user_like;
CREATE TABLE blog_user_like (
    id INT AUTO_INCREMENT PRIMARY KEY COMMENT 'ID',
    user_id INT NOT NULL COMMENT '用户ID',
    article_id INT NOT NULL COMMENT '文章ID',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '点赞时间',
    UNIQUE KEY uk_user_article(user_id, article_id),
    INDEX idx_user_id(user_id),
    INDEX idx_article_id(article_id),
    FOREIGN KEY (user_id) REFERENCES blog_user(uid),
    FOREIGN KEY (article_id) REFERENCES blog_article(aid) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户点赞记录表';

-- ==========================================
-- 8. 用户评论点赞记录表 (blog_user_comment_like)
-- ==========================================
DROP TABLE IF EXISTS blog_user_comment_like;
CREATE TABLE blog_user_comment_like (
    id INT AUTO_INCREMENT PRIMARY KEY COMMENT 'ID',
    user_id INT NOT NULL COMMENT '用户ID',
    comment_id INT NOT NULL COMMENT '评论ID',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '点赞时间',
    UNIQUE KEY uk_user_comment(user_id, comment_id),
    INDEX idx_user_id(user_id),
    INDEX idx_comment_id(comment_id),
    FOREIGN KEY (user_id) REFERENCES blog_user(uid),
    FOREIGN KEY (comment_id) REFERENCES blog_comment(coid) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户评论点赞记录表';

-- ==========================================
-- 测试数据插入
-- ==========================================

-- 插入用户数据 (密码统一为: 123456, MD5加密后为: e10adc3949ba59abbe56e057f20f883e)
INSERT INTO blog_user (username, user_pwd, nick_name, email, gender, introduction) VALUES
('admin', 'e10adc3949ba59abbe56e057f20f883e', '管理员', 'admin@blog.com', 1, '博客系统管理员'),
('zhangsan', 'e10adc3949ba59abbe56e057f20f883e', '张三', 'zhangsan@qq.com', 1, 'Java后端开发工程师，热爱技术分享'),
('lisi', 'e10adc3949ba59abbe56e057f20f883e', '李四', 'lisi@163.com', 2, '前端开发爱好者'),
('wangwu', 'e10adc3949ba59abbe56e057f20f883e', '王五', 'wangwu@gmail.com', 1, '全栈开发者'),
('zhaoliu', 'e10adc3949ba59abbe56e057f20f883e', '赵六', 'zhaoliu@qq.com', 0, '技术博主');

-- 插入分类数据
INSERT INTO blog_category (category_name, description, sort_order) VALUES
('Java开发', 'Java语言相关技术文章', 1),
('Spring框架', 'Spring、Spring Boot、Spring Cloud等', 2),
('数据库', 'MySQL、Redis、MongoDB等数据库技术', 3),
('前端技术', 'Vue、React、JavaScript等前端技术', 4),
('算法与数据结构', '算法题解、数据结构讲解', 5),
('系统设计', '架构设计、系统设计相关', 6),
('工具使用', 'Git、Docker、IDEA等工具教程', 7),
('项目实战', '实战项目分享', 8);

-- 插入标签数据
INSERT INTO blog_tag (tag_name, tag_color) VALUES
('Spring Boot', '#67C23A'),
('MyBatis', '#E6A23C'),
('MySQL', '#409EFF'),
('Redis', '#F56C6C'),
('Vue3', '#42b883'),
('微服务', '#909399'),
('Docker', '#0db7ed'),
('JWT', '#ff6b81'),
('分布式', '#845EC2'),
('面试题', '#FF9671');

-- 插入文章数据
INSERT INTO blog_article (title, summary, content, category_id, author_id, view_count, like_count, status, publish_time) VALUES
('Spring Boot 3.0 快速入门指南', 
 '本文介绍Spring Boot 3.0的核心特性和快速开发实践', 
 '# Spring Boot 3.0 快速入门\n\n## 简介\nSpring Boot 3.0是Spring框架的最新版本...\n\n## 核心特性\n1. 基于Java 17\n2. 支持GraalVM原生镜像\n3. 升级到Spring Framework 6.0\n\n## 快速开始\n```java\n@SpringBootApplication\npublic class Application {\n    public static void main(String[] args) {\n        SpringApplication.run(Application.class, args);\n    }\n}\n```',
 2, 2, 1520, 89, 1, NOW()),

('MyBatis-Plus实战教程：从入门到精通', 
 '详细讲解MyBatis-Plus的核心功能和最佳实践', 
 '# MyBatis-Plus实战教程\n\n## 什么是MyBatis-Plus\nMyBatis-Plus是MyBatis的增强工具...\n\n## 核心功能\n- CRUD接口\n- 条件构造器\n- 代码生成器\n- 分页插件\n\n## 快速使用\n```java\n@Service\npublic class UserServiceImpl extends ServiceImpl<UserMapper, User> {\n    // 继承即可拥有CRUD能力\n}\n```',
 2, 2, 2340, 156, 1, NOW()),

('MySQL索引优化实战', 
 '通过实际案例讲解MySQL索引的创建、优化和使用技巧', 
 '# MySQL索引优化实战\n\n## 索引基础\n索引是数据库性能优化的关键...\n\n## 索引类型\n1. B+Tree索引\n2. Hash索引\n3. 全文索引\n\n## 优化案例\n```sql\n-- 创建联合索引\nCREATE INDEX idx_user_age_name ON user(age, name);\n```',
 3, 2, 1890, 124, 1, NOW()),

('JWT认证完整实现教程', 
 '从零开始实现基于JWT的用户认证系统', 
 '# JWT认证完整实现\n\n## JWT简介\nJSON Web Token是一种无状态认证方案...\n\n## 实现步骤\n1. 添加JWT依赖\n2. 编写JwtHelper工具类\n3. 实现登录接口\n4. 配置拦截器\n\n## 核心代码\n```java\npublic String createToken(Long userId) {\n    return Jwts.builder()\n        .claim("userId", userId)\n        .signWith(SignatureAlgorithm.HS512, key)\n        .compact();\n}\n```',
 2, 3, 3210, 287, 1, NOW()),

('Vue3组合式API最佳实践', 
 'Vue3 Composition API的使用技巧和实战经验', 
 '# Vue3组合式API最佳实践\n\n## setup函数\nsetup是Vue3的核心...\n\n## 响应式API\n- ref\n- reactive\n- computed\n- watch\n\n## 实战示例\n```javascript\nsetup() {\n  const count = ref(0);\n  const increment = () => count.value++;\n  return { count, increment };\n}\n```',
 4, 3, 1650, 98, 1, NOW()),

('Redis分布式锁实现方案对比', 
 '深入分析Redis实现分布式锁的几种方案及优缺点', 
 '# Redis分布式锁实现方案\n\n## 方案一：SETNX\n最基础的实现方式...\n\n## 方案二：SET EX NX\n改进版本，支持过期时间...\n\n## 方案三：Redisson\n生产级别的实现...\n\n## 代码示例\n```java\nBoolean result = redisTemplate.opsForValue()\n    .setIfAbsent(key, value, 30, TimeUnit.SECONDS);\n```',
 3, 4, 2780, 201, 1, NOW()),

('Docker容器化部署Spring Boot应用', 
 '使用Docker部署Spring Boot项目的完整流程', 
 '# Docker部署Spring Boot\n\n## 编写Dockerfile\n```dockerfile\nFROM openjdk:17-jdk-alpine\nADD target/app.jar app.jar\nEXPOSE 8080\nENTRYPOINT ["java", "-jar", "/app.jar"]\n```\n\n## 构建镜像\n```bash\ndocker build -t myapp:1.0 .\n```',
 7, 4, 1420, 76, 1, NOW()),

('LeetCode热题100：双指针专题', 
 '总结LeetCode中双指针算法的经典题目和解题技巧', 
 '# 双指针专题\n\n## 快慢指针\n链表问题常用...\n\n## 对撞指针\n数组问题常用...\n\n## 经典题目\n1. 两数之和\n2. 三数之和\n3. 盛最多水的容器\n\n## 代码模板\n```java\nint left = 0, right = nums.length - 1;\nwhile (left < right) {\n    // 处理逻辑\n}\n```',
 5, 5, 3540, 312, 1, NOW());

-- 插入文章-标签关联数据
INSERT INTO blog_article_tag (article_id, tag_id) VALUES
(1, 1), (1, 2),  -- Spring Boot文章关联Spring Boot和MyBatis标签
(2, 2), (2, 3),  -- MyBatis-Plus文章
(3, 3),          -- MySQL文章
(4, 1), (4, 8),  -- JWT文章
(5, 5),          -- Vue3文章
(6, 4), (6, 9),  -- Redis文章
(7, 1), (7, 7),  -- Docker文章
(8, 10);         -- 算法文章

-- 插入评论数据
INSERT INTO blog_comment (article_id, user_id, parent_id, content, like_count) VALUES
(1, 3, 0, '写得非常详细，对初学者很友好！', 12),
(1, 4, 1, '同意，我就是跟着这篇文章入门的', 5),
(1, 5, 0, '希望能出一期Spring Boot整合其他组件的教程', 8),
(2, 2, 0, 'MyBatis-Plus确实很好用，省了很多代码', 15),
(2, 4, 0, 'LambdaQueryWrapper真的太方便了', 9),
(3, 3, 0, '索引优化这块讲得很透彻', 20),
(3, 5, 0, '请问联合索引的最左匹配原则能详细讲讲吗？', 6),
(4, 2, 0, 'JWT的实现思路很清晰，已经用到项目中了', 18),
(5, 4, 0, 'Vue3的组合式API确实比Options API更灵活', 11),
(6, 3, 0, 'Redisson方案在生产环境用得比较多', 14),
(7, 5, 0, 'Docker部署确实方便，一键启动', 7),
(8, 2, 0, '双指针算法模板很实用，收藏了', 22);

-- ==========================================
-- 查询验证
-- ==========================================

-- 查看所有用户
SELECT uid, username, nick_name, email FROM blog_user WHERE is_deleted = 0;

-- 查看所有分类
SELECT cid, category_name, description FROM blog_category WHERE is_deleted = 0;

-- 查看文章列表（含作者和分类信息）
SELECT 
    a.aid,
    a.title,
    a.summary,
    a.view_count,
    a.like_count,
    c.category_name,
    u.nick_name AS author_name,
    a.create_time
FROM blog_article a
LEFT JOIN blog_category c ON a.category_id = c.cid
LEFT JOIN blog_user u ON a.author_id = u.uid
WHERE a.is_deleted = 0 AND a.status = 1
ORDER BY a.create_time DESC;

-- 查看某篇文章的标签
SELECT 
    a.aid,
    a.title,
    GROUP_CONCAT(t.tag_name) AS tags
FROM blog_article a
LEFT JOIN blog_article_tag at ON a.aid = at.article_id
LEFT JOIN blog_tag t ON at.tag_id = t.tid
WHERE a.aid = 1
GROUP BY a.aid, a.title;

-- 查看文章评论列表（含用户信息）
SELECT 
    c.coid,
    c.content,
    c.like_count,
    u.nick_name AS commenter,
    c.create_time
FROM blog_comment c
LEFT JOIN blog_user u ON c.user_id = u.uid
WHERE c.article_id = 1 AND c.is_deleted = 0
ORDER BY c.create_time DESC;

-- ==========================================
-- 说明
-- ==========================================
-- 1. 所有密码为: 123456 (MD5加密)
-- 2. 表前缀统一为: blog_
-- 3. 已包含逻辑删除字段: is_deleted
-- 4. 已包含乐观锁字段: version
-- 5. 外键约束确保数据完整性
-- 6. 索引优化查询性能
-- ==========================================

-- ==========================================
-- 博客系统 - 额外测试数据
-- 添加更多文章数据
-- ==========================================

USE blog_db;

-- 添加更多文章数据
INSERT INTO blog_article (title, summary, content, category_id, author_id, view_count, like_count, status, publish_time) VALUES

                                                                                                                             ('Spring Security实战：JWT + Redis实现无状态认证',
                                                                                                                              '深入讲解Spring Security与JWT、Redis结合实现企业级认证授权方案',
                                                                                                                              '# Spring Security + JWT + Redis认证\n\n## 架构设计\n\n### 认证流程\n1. 用户登录\n2. 验证用户名密码\n3. 生成JWT Token\n4. Token存入Redis\n5. 返回Token给前端\n\n### 核心代码\n```java\n@Configuration\n@EnableWebSecurity\npublic class SecurityConfig extends WebSecurityConfigurerAdapter {\n    @Override\n    protected void configure(HttpSecurity http) {\n        http.csrf().disable()\n            .sessionManagement().sessionCreationPolicy(SessionCreationPolicy.STATELESS)\n            .and().authorizeRequests()\n            .antMatchers(\"/api/auth/**\").permitAll()\n            .anyRequest().authenticated();\n    }\n}\n```\n\n## Token刷新机制\n使用双Token机制，access_token短期有效，refresh_token长期有效。',
                                                                                                                              2, 2, 2890, 198, 1, NOW()),

                                                                                                                             ('微服务架构设计：从单体到分布式',
                                                                                                                              '探讨微服务架构的演进过程和最佳实践',
                                                                                                                              '# 微服务架构设计\n\n## 为什么要微服务\n- 独立部署\n- 技术栈灵活\n- 团队自治\n- 故障隔离\n\n## 服务拆分原则\n1. 单一职责\n2. 服务自治\n3. 轻量级通信\n4. 接口契约\n\n## 核心组件\n- 服务注册与发现：Nacos/Eureka\n- 配置中心：Nacos Config\n- 网关：Spring Cloud Gateway\n- 负载均衡：LoadBalancer\n- 熔断降级：Sentinel\n\n## 最佳实践\n```yaml\nspring:\n  cloud:\n    nacos:\n      discovery:\n        server-addr: localhost:8848\n```',
                                                                                                                              6, 3, 3450, 267, 1, NOW()),

                                                                                                                             ('React Hooks深度解析与实战',
                                                                                                                              '全面解析React Hooks的原理和高级用法',
                                                                                                                              '# React Hooks深度解析\n\n## useState原理\n```javascript\nconst [count, setCount] = useState(0);\n\n// 函数式更新\nsetCount(prev => prev + 1);\n```\n\n## useEffect详解\n```javascript\nuseEffect(() => {\n  // 副作用逻辑\n  return () => {\n    // 清理函数\n  };\n}, [dependencies]);\n```\n\n## 自定义Hooks\n```javascript\nfunction useLocalStorage(key, initialValue) {\n  const [value, setValue] = useState(() => {\n    const item = localStorage.getItem(key);\n    return item ? JSON.parse(item) : initialValue;\n  });\n  \n  useEffect(() => {\n    localStorage.setItem(key, JSON.stringify(value));\n  }, [key, value]);\n  \n  return [value, setValue];\n}\n```',
                                                                                                                              4, 3, 2120, 156, 1, NOW()),

                                                                                                                             ('Kubernetes入门到实战：容器编排详解',
                                                                                                                              '从零开始学习K8s，掌握容器编排核心技术',
                                                                                                                              '# Kubernetes入门\n\n## 核心概念\n- Pod：最小调度单位\n- Service：服务发现和负载均衡\n- Deployment：无状态应用部署\n- ConfigMap/Secret：配置管理\n\n## 部署示例\n```yaml\napiVersion: apps/v1\nkind: Deployment\nmetadata:\n  name: nginx-deployment\nspec:\n  replicas: 3\n  selector:\n    matchLabels:\n      app: nginx\n  template:\n    metadata:\n      labels:\n        app: nginx\n    spec:\n      containers:\n      - name: nginx\n        image: nginx:1.19\n        ports:\n        - containerPort: 80\n```\n\n## 常用命令\n```bash\nkubectl get pods\nkubectl describe pod <pod-name>\nkubectl logs <pod-name>\nkubectl exec -it <pod-name> -- /bin/bash\n```',
                                                                                                                              7, 4, 4210, 312, 1, NOW()),

                                                                                                                             ('消息队列实战：RabbitMQ与Kafka对比',
                                                                                                                              '深入对比两大主流消息队列的特性和应用场景',
                                                                                                                              '# 消息队列对比\n\n## RabbitMQ特点\n- AMQP协议\n- 支持多种消息模式\n- 消息确认机制完善\n- 适合复杂路由场景\n\n## Kafka特点\n- 高吞吐量\n- 分区有序\n- 消息持久化\n- 适合大数据场景\n\n## 选型建议\n| 场景 | 推荐 |\n|------|------|\n| 订单系统 | RabbitMQ |\n| 日志采集 | Kafka |\n| 实时计算 | Kafka |\n| 延迟队列 | RabbitMQ |\n\n## Spring Boot集成\n```java\n@RabbitListener(queues = \"order.queue\")\npublic void handleOrder(Order order) {\n    // 处理订单\n}\n```',
                                                                                                                              6, 4, 2780, 189, 1, NOW()),

                                                                                                                             ('ElasticSearch全文搜索实战',
                                                                                                                              '从入门到实战，掌握ES搜索引擎核心技术',
                                                                                                                              '# ElasticSearch实战\n\n## 基础概念\n- Index：索引（类似数据库）\n- Type：类型（已废弃）\n- Document：文档（类似行）\n- Field：字段（类似列）\n\n## 创建索引\n```json\nPUT /blog\n{\n  \"mappings\": {\n    \"properties\": {\n      \"title\": { \"type\": \"text\", \"analyzer\": \"ik_max_word\" },\n      \"content\": { \"type\": \"text\", \"analyzer\": \"ik_smart\" },\n      \"createTime\": { \"type\": \"date\" }\n    }\n  }\n}\n```\n\n## 搜索查询\n```json\nGET /blog/_search\n{\n  \"query\": {\n    \"bool\": {\n      \"must\": [\n        { \"match\": { \"title\": \"Spring Boot\" } }\n      ],\n      \"filter\": [\n        { \"range\": { \"createTime\": { \"gte\": \"2024-01-01\" } } }\n      ]\n    }\n  },\n  \"highlight\": {\n    \"fields\": { \"title\": {} }\n  }\n}\n```',
                                                                                                                              3, 5, 3560, 245, 1, NOW()),

                                                                                                                             ('Git工作流最佳实践',
                                                                                                                              '团队协作必备的Git分支管理和工作流规范',
                                                                                                                              '# Git工作流最佳实践\n\n## Git Flow模型\n- master：生产分支\n- develop：开发分支\n- feature/*：功能分支\n- release/*：发布分支\n- hotfix/*：热修复分支\n\n## 常用命令\n```bash\n# 创建功能分支\ngit checkout -b feature/user-login develop\n\n# 完成功能开发\ngit checkout develop\ngit merge --no-ff feature/user-login\ngit branch -d feature/user-login\n\n# 创建发布分支\ngit checkout -b release/1.0.0 develop\n\n# 发布上线\ngit checkout master\ngit merge --no-ff release/1.0.0\ngit tag -a v1.0.0 -m \"Release version 1.0.0\"\n```\n\n## Commit规范\n- feat: 新功能\n- fix: 修复Bug\n- docs: 文档更新\n- style: 代码格式\n- refactor: 重构\n- test: 测试\n- chore: 构建/工具',
                                                                                                                              7, 2, 4890, 378, 1, NOW()),

                                                                                                                             ('设计模式实战：策略模式消除if-else',
                                                                                                                              '通过实际案例讲解策略模式的应用',
                                                                                                                              '# 策略模式实战\n\n## 问题场景\n```java\n// 糟糕的代码\nif (\"alipay\".equals(payType)) {\n    // 支付宝支付\n} else if (\"wechat\".equals(payType)) {\n    // 微信支付\n} else if (\"unionpay\".equals(payType)) {\n    // 银联支付\n}\n```\n\n## 策略模式重构\n```java\n// 策略接口\npublic interface PayStrategy {\n    void pay(BigDecimal amount);\n}\n\n// 具体策略\n@Component(\"alipay\")\npublic class AlipayStrategy implements PayStrategy {\n    @Override\n    public void pay(BigDecimal amount) {\n        // 支付宝支付逻辑\n    }\n}\n\n// 策略上下文\n@Service\npublic class PayContext {\n    @Autowired\n    private Map<String, PayStrategy> strategyMap;\n    \n    public void pay(String payType, BigDecimal amount) {\n        strategyMap.get(payType).pay(amount);\n    }\n}\n```',
                                                                                                                              6, 3, 2340, 167, 1, NOW()),

                                                                                                                             ('性能优化：JVM调优实战指南',
                                                                                                                              '深入JVM内存模型，掌握性能调优技巧',
                                                                                                                              '# JVM调优实战\n\n## 内存结构\n- 堆（Heap）：对象实例\n- 方法区（Metaspace）：类信息\n- 栈（Stack）：方法调用\n- 本地方法栈：Native方法\n- 程序计数器：执行位置\n\n## 垃圾回收器\n- Serial：单线程\n- Parallel：多线程\n- CMS：低延迟\n- G1：大堆内存\n- ZGC：超低延迟\n\n## 常用JVM参数\n```bash\n-Xms4g -Xmx4g\n-XX:+UseG1GC\n-XX:MaxGCPauseMillis=200\n-XX:+HeapDumpOnOutOfMemoryError\n-XX:HeapDumpPath=/logs/heap.hprof\n```\n\n## 监控工具\n- jps：进程列表\n- jstat：GC统计\n- jmap：内存映射\n- jstack：线程堆栈\n- VisualVM：图形化监控',
                                                                                                                              1, 5, 3120, 234, 1, NOW()),

                                                                                                                             ('前端工程化：Webpack5配置详解',
                                                                                                                              '从零配置Webpack5，构建现代化前端项目',
                                                                                                                              '# Webpack5配置详解\n\n## 基础配置\n```javascript\nmodule.exports = {\n  entry: \"./src/index.js\",\n  output: {\n    path: path.resolve(__dirname, \"dist\"),\n    filename: \"[name].[contenthash].js\",\n    clean: true\n  },\n  module: {\n    rules: [\n      {\n        test: /\\.js$/,\n        exclude: /node_modules/,\n        use: \"babel-loader\"\n      },\n      {\n        test: /\\.css$/,\n        use: [\"style-loader\", \"css-loader\"]\n      }\n    ]\n  }\n}\n```\n\n## 优化配置\n```javascript\noptimization: {\n  splitChunks: {\n    chunks: \"all\",\n    cacheGroups: {\n      vendor: {\n        test: /[\\\\/]node_modules[\\\\/]/,\n        name: \"vendors\",\n        chunks: \"all\"\n      }\n    }\n  }\n}\n```',
                                                                                                                              4, 4, 1980, 145, 1, NOW()),

                                                                                                                             ('Python数据分析：Pandas高级技巧',
                                                                                                                              '掌握Pandas数据处理的高级用法',
                                                                                                                              '# Pandas高级技巧\n\n## 数据读取\n```python\nimport pandas as pd\n\n# 读取CSV\ndf = pd.read_csv(\"data.csv\", encoding=\"utf-8\")\n\n# 读取Excel\ndf = pd.read_excel(\"data.xlsx\", sheet_name=\"Sheet1\")\n```\n\n## 数据清洗\n```python\n# 处理缺失值\ndf.fillna(0, inplace=True)\ndf.dropna(subset=[\"name\"], inplace=True)\n\n# 去重\ndf.drop_duplicates(subset=[\"id\"], keep=\"first\", inplace=True)\n\n# 类型转换\ndf[\"date\"] = pd.to_datetime(df[\"date\"])\ndf[\"price\"] = df[\"price\"].astype(float)\n```\n\n## 数据聚合\n```python\n# 分组统计\nresult = df.groupby(\"category\").agg({\n    \"sales\": \"sum\",\n    \"price\": \"mean\",\n    \"id\": \"count\"\n}).reset_index()\n```',
                                                                                                                              5, 5, 2670, 189, 1, NOW()),

                                                                                                                             ('面试必备：Java并发编程核心知识点',
                                                                                                                              '总结Java并发编程高频面试题和核心知识',
                                                                                                                              '# Java并发编程核心\n\n## 线程安全\n- 原子性：synchronized, Lock\n- 可见性：volatile\n- 有序性：happens-before\n\n## 线程池\n```java\nThreadPoolExecutor executor = new ThreadPoolExecutor(\n    5,                      // 核心线程数\n    10,                     // 最大线程数\n    60L, TimeUnit.SECONDS,  // 空闲时间\n    new LinkedBlockingQueue<>(100),  // 任务队列\n    new ThreadPoolExecutor.CallerRunsPolicy()  // 拒绝策略\n);\n```\n\n## 锁机制\n- ReentrantLock：可重入锁\n- ReadWriteLock：读写锁\n- StampedLock：乐观读锁\n\n## CAS原理\n```java\nAtomicInteger count = new AtomicInteger(0);\ncount.compareAndSet(0, 1);  // CAS操作\ncount.incrementAndGet();     // 原子自增\n```',
                                                                                                                              1, 2, 5230, 412, 1, NOW());

-- 添加文章-标签关联
INSERT INTO blog_article_tag (article_id, tag_id) VALUES
                                                      (9, 1), (9, 4), (9, 8),   -- Spring Security文章
                                                      (10, 6), (10, 9),          -- 微服务文章
                                                      (11, 5),                   -- React文章
                                                      (12, 7), (12, 6),          -- K8s文章
                                                      (13, 4), (13, 9),          -- 消息队列文章
                                                      (14, 3), (14, 9),          -- ES文章
                                                      (15, 7),                   -- Git文章
                                                      (16, 1),                   -- 设计模式文章
                                                      (17, 1), (17, 10),         -- JVM文章
                                                      (18, 5),                   -- Webpack文章
                                                      (19, 10),                  -- Python文章
                                                      (20, 1), (20, 10);         -- 并发编程文章

-- 添加更多评论
INSERT INTO blog_comment (article_id, user_id, parent_id, content, like_count) VALUES
                                                                                   (9, 3, 0, 'Spring Security讲得很透彻，正好项目要用到', 18),
                                                                                   (9, 4, 0, 'JWT + Redis方案确实是目前主流的做法', 12),
                                                                                   (10, 2, 0, '微服务拆分原则总结得很好', 15),
                                                                                   (11, 5, 0, 'useEffect的清理函数终于搞明白了', 9),
                                                                                   (12, 3, 0, 'K8s入门教程很实用，收藏了', 21),
                                                                                   (13, 4, 0, 'Kafka和RabbitMQ的对比很清晰', 14),
                                                                                   (14, 2, 0, 'ES全文搜索正好要学，感谢分享', 11),
                                                                                   (15, 5, 0, 'Git Flow工作流确实很规范', 25),
                                                                                   (16, 3, 0, '策略模式消除if-else，代码瞬间优雅了', 19),
                                                                                   (17, 4, 0, 'JVM调优是高级开发必备技能', 16),
                                                                                   (20, 2, 0, '并发编程面试必看！', 28);

-- 查看新增文章
SELECT aid, title, view_count, like_count FROM blog_article WHERE aid > 8 ORDER BY aid;
