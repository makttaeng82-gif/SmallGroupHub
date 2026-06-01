package com.smallgrouphub.backend;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class BackendApplication {

	// Spring Boot 애플리케이션의 시작점입니다.
	// IntelliJ에서 이 main 메서드를 실행하면 내장 Tomcat 서버가 8080 포트로 뜹니다.
	public static void main(String[] args) {
		SpringApplication.run(BackendApplication.class, args);
	}

}
