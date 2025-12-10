package com.jeuxvideo.jeuxvideo;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.data.mongodb.config.EnableMongoAuditing;

@SpringBootApplication
@EnableMongoAuditing
public class JeuxVideoApiCollectionApplication {

	public static void main(String[] args) {
		SpringApplication.run(JeuxVideoApiCollectionApplication.class, args);
	}

}
