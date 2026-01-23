package com.atguigu.aspect;

import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.annotation.AfterReturning;
import org.aspectj.lang.annotation.AfterThrowing;
import org.aspectj.lang.annotation.Aspect;
import org.springframework.stereotype.Component;
import com.atguigu.utils.Result;
import java.util.Arrays;
import java.util.Date;

@Aspect
@Component
public class LogAspect {

    // 方法执行成功后触发（返回了Result对象）
    //通知类型
    @AfterReturning(
            pointcut = "execution(* com.atguigu.service.impl.UserServiceImpl.*(..))",
            returning = "result"  // 拿到返回值，改名result
    )
    //通知内容
    public void logAfterSuccess(JoinPoint joinPoint, Object result) {
        String methodName = joinPoint.getSignature().getName();

        // ✅ 检查返回码是不是200（成功）
        if (result != null && result instanceof Result) {
            Result r = (Result) result;
            if (r.getCode() == 200) {
                System.out.println("【AOP日志】✅ 方法：" + methodName + " 执行成功！");
                System.out.println("【AOP日志】返回数据：" + r.getData());
            } else {
                System.out.println("【AOP日志】❌ 方法：" + methodName + " 执行失败！");
                System.out.println("【AOP日志】错误码：" + r.getCode() + "，消息：" + r.getMessage());
            }
        }
        System.out.println("【AOP日志】执行时间：" + new Date());
    }

    // 方法抛出异常时触发（比如数据库挂了）
    @AfterThrowing(
            pointcut = "execution(* com.atguigu.service.impl.UserServiceImpl.*(..))",
            throwing = "ex"
    )
    public void logAfterException(JoinPoint joinPoint, Exception ex) {
        String methodName = joinPoint.getSignature().getName();
        System.out.println("【AOP日志】💥 方法：" + methodName + " 抛出异常！");
        System.out.println("【AOP日志】异常信息：" + ex.getMessage());
    }
}
