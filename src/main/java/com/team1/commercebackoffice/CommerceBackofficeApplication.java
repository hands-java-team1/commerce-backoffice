package com.team1.commercebackoffice;

import com.team1.commercebackoffice.customer.repository.CustomerRepository;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.EnableAutoConfiguration;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.data.jpa.repository.config.EnableJpaAuditing;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;

@SpringBootApplication
@EnableJpaAuditing
public class CommerceBackofficeApplication {

    public static void main(String[] args) {
        SpringApplication.run(CommerceBackofficeApplication.class, args);
    }

}
