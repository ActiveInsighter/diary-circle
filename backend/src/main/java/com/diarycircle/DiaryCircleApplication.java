package com.diarycircle;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
@MapperScan("com.diarycircle.module.**.mapper")
public class DiaryCircleApplication {

    public static void main(String[] args) {
        SpringApplication.run(DiaryCircleApplication.class, args);
    }
}
