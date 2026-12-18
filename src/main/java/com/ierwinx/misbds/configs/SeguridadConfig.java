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
                .requestMatchers("/alumnos/").hasRole(Rol.USUARIO.name())
                .requestMatchers("/alumnos/agregar", "/alumnos/editar/**", "/alumnos/eliminar/**").hasRole(Rol.ADMIN.name())
                .anyRequest().authenticated()
            )
            .formLogin(login -> login
                .loginPage("/")
                .loginProcessingUrl("/login")
                .usernameParameter("correo")
                .passwordParameter("password")
                .defaultSuccessUrl("/alumnos/", true)
                .failureUrl("/?error")
                .permitAll()
            )
            .logout(salida -> salida.logoutSuccessUrl("/logout"))
            .httpBasic(withDefaults());
        
        return http.build();
    }

    @Bean
    public PasswordEncoder codificadorDeContrasenas() {
        return PasswordEncoderFactories.createDelegatingPasswordEncoder();
    }

}
