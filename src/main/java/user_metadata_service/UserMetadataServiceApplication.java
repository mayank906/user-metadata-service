package user_metadata_service;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.domain.EntityScan;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;

@EntityScan(basePackages = {"user_metadata_service.entity"})
@EnableJpaRepositories(basePackages = {"user_metadata_service.repository"})

@SpringBootApplication
public class UserMetadataServiceApplication {

	public static void main(String[] args) {
		SpringApplication.run(UserMetadataServiceApplication.class, args);
	}

}
