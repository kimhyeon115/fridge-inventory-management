package com.hyeon.fridge;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.data.jpa.repository.config.EnableJpaAuditing;

import io.github.cdimascio.dotenv.Dotenv;

@EnableJpaAuditing
@SpringBootApplication
public class FridgeInventoryManagementApplication {

	public static void main(String[] args) {
		// .env 파일을 읽어서 시스템 프로퍼티로 등록
        Dotenv dotenv = Dotenv.configure()
                .ignoreIfMissing() // 파일이 없어도 에러 내지 않음 (운영 서버 환경 배려)
                .load();
        
        dotenv.entries().forEach(entry -> {
            System.setProperty(entry.getKey(), entry.getValue());
        });
        
		SpringApplication.run(FridgeInventoryManagementApplication.class, args);
	}

}
