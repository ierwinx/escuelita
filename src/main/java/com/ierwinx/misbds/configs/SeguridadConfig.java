package com.ierwinx.misbds.configs;

import static org.springframework.security.config.Customizer.withDefaults;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.crypto.factory.PasswordEncoderFactories;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

import com.ierwinx.misbds.entities.Rol;


@Configuration
public class SeguridadConfig {
    
    @Bean
    public SecurityFilterChain seguridad(HttpSecurity http) {
        http
            .authorizeHttpRequests(reglas -> reglas
                .requestMatchers("/css/**", "/js/**", "/", "/login").permitAll()
                .requestMatchers("/logout").hasAnyRole(Rol.ADMIN.name(), Rol.USUARIO.name())
                .requestMatchers("/usuarios").hasRole(Rol.USUARIO.name())
                .requestMatchers("/usuarios/agregar").hasRole(Rol.ADMIN.name())
                .requestMatchers("/usuarios/eliminar").hasRole(Rol.ADMIN.name())
                .anyRequest().authenticated()
            )
            .formLogin(login -> login
                .loginPage("/login")
                .usernameParameter("correo")
                .passwordParameter("contrasena")
            )
            .logout(salida -> salida.logoutSuccessUrl("/login?salida"))
            .httpBasic(withDefaults());
        
        return http.build();
    }

    @Bean
    public PasswordEncoder codificadorDeContrasenas() {
        return PasswordEncoderFactories.createDelegatingPasswordEncoder();
    }

}
