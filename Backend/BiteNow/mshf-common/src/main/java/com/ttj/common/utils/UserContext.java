package com.ttj.common.utils;

public class UserContext {


    private static final ThreadLocal<Long> tl = new ThreadLocal<>();
    private static final ThreadLocal<Long> EmployeeTl = new ThreadLocal<>();
    /**
     * 保存当前登录用户信息到ThreadLocal
     * @param userId 用户id
     */
    public static void setUser(Long userId) {
        tl.set(userId);
    }

    /**
     * 获取当前登录用户信息
     * @return 用户id
     */
    public static Long getUser() {
        return tl.get();
    }

    /**
     * 移除当前登录用户信息
     */
    public static void removeUser(){
        tl.remove();
    }

    //  建立类型
    public static void setEmployee(Long EmployeeType) {
        System.out.println("存储employee的信息");
        EmployeeTl.set(EmployeeType);
    }

    //  获取类型
    public static Long getEmployee() {
        return EmployeeTl.get();
    }
    public static void removeEmployee(){
        EmployeeTl.remove();
    }
}
