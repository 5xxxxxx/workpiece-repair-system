package cn.mhauto.workpiecerepairsystem;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * 工件维修系统启动类
 * 
 * @author system
 * @since 2025-09-23
 */
@SpringBootApplication
@MapperScan("cn.mhauto.workpiecerepairsystem.mapper")
public class WorkpieceRepairSystemApplication {

    public static void main(String[] args) {
        SpringApplication.run(WorkpieceRepairSystemApplication.class, args);
    }

}
