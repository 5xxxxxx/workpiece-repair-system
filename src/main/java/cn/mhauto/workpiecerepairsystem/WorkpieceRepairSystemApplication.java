package cn.mhauto.workpiecerepairsystem;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
@MapperScan("cn.mhauto.workpiecerepairsystem.mapper")
public class WorkpieceRepairSystemApplication {

    public static void main(String[] args) {
        SpringApplication.run(WorkpieceRepairSystemApplication.class, args);
    }

}
