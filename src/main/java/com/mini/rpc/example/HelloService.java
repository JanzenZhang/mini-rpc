package com.mini.rpc.example;

/**
 * 示例服务接口：定义可供远程调用的方法。
 */
public interface HelloService {

    /**
     * 向指定名称打招呼。
     *
     * @param name 名称
     * @return 问候语
     */
    String sayHello(String name);

    /**
     * 计算两个整数之和。
     *
     * @param a 第一个整数
     * @param b 第二个整数
     * @return 两数之和
     */
    int add(int a, int b);
}
