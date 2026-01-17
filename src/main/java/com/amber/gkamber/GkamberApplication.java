package com.amber.gkamber;


import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.ApplicationContext;
import org.springframework.context.annotation.EnableAspectJAutoProxy;
import org.springframework.data.jpa.repository.config.EnableJpaAuditing;

import java.util.Arrays;

@SpringBootApplication
@EnableAspectJAutoProxy
@EnableJpaAuditing
public class GkamberApplication {

	public static void main(String[] args) {
		 ApplicationContext context = SpringApplication.run(GkamberApplication.class, args);
		String[] activeProfiles = context.getEnvironment().getActiveProfiles();
		System.out.println("🔍 ACTIVE PROFILES: " + Arrays.toString(activeProfiles));
	}

}
