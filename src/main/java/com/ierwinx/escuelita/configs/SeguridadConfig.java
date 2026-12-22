package com.ierwinx.escuelita.configs;

import static org.springframework.security.config.Customizer.withDefaults;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.crypto.factory.PasswordEncoderFactories;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

import com.ierwinx.escuelita.entities.Rol;


@Configuration
public class SeguridadConfig {
    
    @Bean
    public SecurityFilterChain seguridad(HttpSecurity http) {
        http
            .authorizeHttpRequests(reglas -> reglas
                .requestMatchers("/css/**", "/js/**", "/", "/login").permitAll()
                .requestMatchers("/logout", "/usuario/getName", "/alumnos/").hasAnyRole(Rol.ADMIN.name(), Rol.USUARIO.name())
                .requestMatchers("/alumnos/agregar", "/alumnos/editar/**", "/alumnos/eliminar/**", "/alumnos/exportar/**", "/alumnos/ver/**").hasRole(Rol.ADMIN.name())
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
            .headers(headers -> headers.frameOptions(frame -> frame.sameOrigin()))   // permite iframes de este mismo sitio
            .httpBasic(withDefaults());
        
        return http.build();
    }

    @Bean
    public PasswordEncoder codificadorDeContrasenas() {
        return PasswordEncoderFactories.createDelegatingPasswordEncoder();
    }

}
