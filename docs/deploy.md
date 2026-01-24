##Redis部署经验

 一、环境准备
 
1.1 工具安装
  - MobaXterm：SSH客户端，用于连接Linux虚拟机
  - Redis 6.2+：服务端程序
  - SpringBoot 2.7+：后端框架

1.2 Linux服务器配置
*关闭防火墙（CentOS/RHEL）

  sudo systemctl stop firewalld
  
  sudo systemctl disable firewalld
  
  *或Ubuntu系统
  
  sudo ufw disable

二、Redis服务器配置

2.1 修改核心配置

1.备份原配置文件
   cp /root/redis-6.2.14/redis.conf
   
2.关键修改项

   bind 0.0.0.0 监听所有网络端口
   
   protected-mode no 关闭保护模式
   
   port:6379 默认端口
   
   requirepass your_redis_password 设置访问密码
   
2.2 启动Redis服务

   redis-server /root/redis-6.2.14/redis.conf &  后台启动
   
   ps -ef  | grep redis 验证进程
   
三、客户端连接测试

3.1 MobaXterm

  redis-cli 本地登陆测试
  
  auth your_redis_password 密码认证
  
  ping  测试响应,返回pong便是成功
  
3.2 远程连接测试

  redis-cli -h 192.168.x.x -p 6379 本机连接虚拟机Redis
  
  auth your_redis_password  认证
  
  keys * 查看所有的key

四、SpringBoot项目集成

4.1 application.yml配置

  spring:
  
    data:
    
      redis:
      
        host: 192.168.73.135
        
        port: 6379
        
        password: 123456 # 如果Redis没有密码则留空
        
        timeout: 10000ms
        
        database: 0
        
        
 配置要点:
 
  host:虚拟机IP
  
  port:端口默认6379
  
  password:与redis.conf一致
  
  timeout:防止连接超时
  
五、安全加固(生产环境)

  开发环境可以关闭保护模式,生产环境必须开启
  
  # 生产环境推荐
  
    bind 127.0.0.1  # 仅监听本地
    
    protected-mode yes  # 开启保护
    
    requirepass 复杂密码  # 强密码
    
六、验证清单

部署后检查:

redis-cli ping 返回pong

redis-cli -h 虚拟机ip 能远程连接

SpringBoot启动不报Redis连接错误

info server 查询服务器信息正常

网络策略允许6379端口通信
  
