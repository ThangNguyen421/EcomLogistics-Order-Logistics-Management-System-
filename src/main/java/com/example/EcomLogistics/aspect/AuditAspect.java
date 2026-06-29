package com.example.EcomLogistics.aspect;

import com.example.EcomLogistics.service.AuditLogService;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.http.HttpServletRequest;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.reflect.MethodSignature;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

@Aspect
@Component
public class AuditAspect {

    @Autowired
    private AuditLogService auditLogService;

    @Autowired
    private ObjectMapper objectMapper;

    @Around("execution(* com.example.EcomLogistics.service.*.*(..)) && !execution(* com.example.EcomLogistics.service.AuditLogService.*(..))")
    public Object auditMethod(ProceedingJoinPoint joinPoint) throws Throwable {
        MethodSignature signature = (MethodSignature) joinPoint.getSignature();
        String methodName = signature.getName();
        String className = signature.getDeclaringType().getSimpleName();

        // Xác định EntityType từ className (vd: OrderServiceImpl -> Order)
        String entityType = className.replace("ServiceImpl", "").replace("Service", "");
        
        // Xác định action từ tên hàm
        String action = "UNKNOWN";
        if (methodName.startsWith("create") || methodName.startsWith("add")) {
            action = "CREATE";
        } else if (methodName.startsWith("update") || methodName.startsWith("confirm") || methodName.startsWith("cancel")) {
            action = "UPDATE";
        } else if (methodName.startsWith("delete") || methodName.startsWith("remove")) {
            action = "DELETE";
        } else {
            // Không log các hàm read-only (get, find) trừ khi là login/logout
            if (!methodName.startsWith("login") && !methodName.startsWith("logout") && !methodName.startsWith("register")) {
                return joinPoint.proceed();
            }
        }

        // Lấy thông tin Request
        String ipAddress = getClientIp();
        
        // Capture arguments (thông tin mới)
        Object[] args = joinPoint.getArgs();
        String newValue = null;
        if (args.length > 0) {
            try {
                newValue = objectMapper.writeValueAsString(args[0]);
            } catch (Exception e) {
                newValue = "Cannot serialize argument";
            }
        }

        // Thực thi hàm gốc
        Object result = joinPoint.proceed();

        // Ghi log
        // Lấy ID nếu có thể (thường nằm trong arguments hoặc result)
        Long entityId = null;
        if (result != null) {
             try {
                 java.lang.reflect.Method getIdMethod = result.getClass().getMethod("getId");
                 entityId = (Long) getIdMethod.invoke(result);
             } catch (Exception e) {
                 // Ignore
             }
        } else if (args.length > 0 && args[0] instanceof Long) {
            entityId = (Long) args[0];
        }

        // Với login/logout/register đã được log trong service nên ta bỏ qua ở đây
        if (!methodName.startsWith("login") && !methodName.startsWith("logout") && !methodName.startsWith("register")) {
            auditLogService.log(action, entityType, entityId, null, newValue, ipAddress);
        }

        return result;
    }

    private String getClientIp() {
        try {
            HttpServletRequest request = ((ServletRequestAttributes) RequestContextHolder.currentRequestAttributes()).getRequest();
            String xfHeader = request.getHeader("X-Forwarded-For");
            if (xfHeader == null) {
                return request.getRemoteAddr();
            }
            return xfHeader.split(",")[0];
        } catch (Exception e) {
            return "UNKNOWN";
        }
    }
}
