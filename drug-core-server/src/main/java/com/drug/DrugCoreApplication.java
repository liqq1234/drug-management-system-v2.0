package com.drug;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
@MapperScan("com.drug.mapper")
public class DrugCoreApplication {

    public static void main(String[] args) {
        SpringApplication.run(DrugCoreApplication.class, args);
        System.out.println("=================================================");
        System.out.println("药品核心服务端 (Drug Core Server) 启动成功！");
        System.out.println("接口文档地址: http://localhost:8080/doc.html");
        System.out.println("=================================================");
    }
}
