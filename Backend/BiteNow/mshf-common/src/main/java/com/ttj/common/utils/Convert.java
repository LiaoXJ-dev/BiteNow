package com.ttj.common.utils;

/**
 * 对原对象进行计算，设置到目标对象中
 * todo（原对象处理复制时，无法成功的，这个就手动补对不上的。）
 **/
public interface Convert<R,T>{
    void convert(R origin, T target);
}