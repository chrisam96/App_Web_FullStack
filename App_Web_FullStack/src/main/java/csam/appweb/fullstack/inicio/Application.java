package csam.appweb.fullstack.inicio;

import java.util.TimeZone;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.domain.EntityScan;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;
import org.springframework.web.client.RestTemplate;

import jakarta.annotation.PostConstruct;

@ComponentScan(basePackages = {
		"csam.appweb.fullstack.configuration",
	  //"csam.appweb.fullstack.seguridad.*",
		"csam.appweb.fullstack.seguridad.jwt",
		"csam.appweb.fullstack.error",
		"csam.appweb.fullstack.controller", 
		"csam.appweb.fullstack.service", 
		"csam.appweb.fullstack.dao", 
		"csam.appweb.fullstack.model"} )
@EntityScan (basePackages = {"csam.appweb.fullstack.model"})
@EnableJpaRepositories (basePackages = {"csam.appweb.fullstack.dao"} )
@SpringBootApplication
public class Application {

	public static void main(String[] args) {
		System.out.println("Arrancó la aplicación");
		SpringApplication.run(Application.class, args);
	}
	
	//Configura la hora en el servidor de Java/Jakarta
    @PostConstruct
    public void init() {
        TimeZone.setDefault(TimeZone.getTimeZone("America/Mexico_City"));
    }
    
    @Bean
	public RestTemplate restTemplateBasico() {
		return new RestTemplate();
	}
}
