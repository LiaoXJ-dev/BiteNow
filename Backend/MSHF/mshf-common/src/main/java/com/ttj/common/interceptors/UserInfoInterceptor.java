package com.ttj.common.interceptors;

import com.ttj.common.utils.UserContext;
import cn.hutool.core.util.StrUtil;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.web.servlet.HandlerInterceptor;

public class UserInfoInterceptor implements HandlerInterceptor {

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
        // 1. 获取两个header
        String userInfoStr = request.getHeader("user-info");
        String employeeInfoStr = request.getHeader("employee-info");
        // 2. 解析userId，增加数字转换异常保护，防止非法header导致服务500

        System.out.println("我的用户id和employeeid"+userInfoStr+"||||"+employeeInfoStr);
        if (StrUtil.isNotBlank(userInfoStr)) {
            Long userId;
            try {
                userId = Long.valueOf(userInfoStr);
                UserContext.setUser(userId);
            } catch (NumberFormatException e) {
                response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
                return false;
            }
        }

        //  解析employeeId
        if (StrUtil.isNotBlank(employeeInfoStr)) {
            Long employeeId;
            try {
                employeeId = Long.valueOf(employeeInfoStr);
                UserContext.setEmployee(employeeId);
            } catch (NumberFormatException e) {
                response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
                return false;
            }
        }
        return true;
    }

    @Override
    public void afterCompletion(HttpServletRequest request, HttpServletResponse response, Object handler, Exception ex) throws Exception {
        // 请求结束清除，防止线程复用污染
        UserContext.removeUser();
         UserContext.removeEmployee();
    }
}
