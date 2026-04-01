package com.paymall;

import org.apache.ibatis.annotations.Mapper;
import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
@MapperScan("com.paymall.mapper")
public class PayMallApplication {

    public static void main(String[] args) {
        SpringApplication.run(PayMallApplication.class, args);
    }
}
