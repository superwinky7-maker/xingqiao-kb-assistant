package com.xingqiao.kb;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.ConfigurationPropertiesScan;

@SpringBootApplication
@ConfigurationPropertiesScan
@MapperScan("com.xingqiao.kb.mapper")
public class XingqiaoKbApplication {

    public static void main(String[] args) {
        SpringApplication.run(XingqiaoKbApplication.class, args);
    }
}