package com.ttj.common.exception;

/**
 * 业务异常
 */
public class BaseException extends RuntimeException {


    //
    public BaseException() {
    }

    public BaseException(String msg) {
        //  super调用父类的构造方法，且该构造方法，参数为 string
        super(msg);
    }

}
