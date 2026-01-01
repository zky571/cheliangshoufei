package com.parking.system;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * 项目启动类
 */
@SpringBootApplication
@MapperScan("com.parking.system.mapper") // 扫描Mapper接口
public class ParkingSystemApplication {

    public static void main(String[] args) {
        SpringApplication.run(ParkingSystemApplication.class, args);
        System.out.println("=====================================");
        System.out.println("车辆收费管理系统启动成功！");
        System.out.println("访问地址：http://localhost:8080");
        System.out.println("=====================================");
    }
}