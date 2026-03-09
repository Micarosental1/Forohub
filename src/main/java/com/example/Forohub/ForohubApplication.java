package com.example.Forohub;

import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;

import com.example.Forohub.domain.usuario.Usuario;
import com.example.Forohub.domain.usuario.UsuarioRepository;

@SpringBootApplication
public class ForohubApplication {

	public static void main(String[] args) {
		SpringApplication.run(ForohubApplication.class, args);
	}


@Bean
public CommandLineRunner inicializarUsuario(UsuarioRepository repository) {
    return args -> {
        
        if (repository.findByLogin("admin") == null) {
            var passwordHash = new org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder().encode("123456");
            var admin = new Usuario(); 
            admin.setLogin("admin");
            admin.setClave(passwordHash);
            repository.save(admin);
            System.out.println("¡USUARIO 'admin' CREADO CON ÉXITO!");
        }
    };
}	
}
