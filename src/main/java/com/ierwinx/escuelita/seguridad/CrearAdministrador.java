package com.ierwinx.escuelita.seguridad;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import com.ierwinx.escuelita.entities.Rol;
import com.ierwinx.escuelita.entities.Usuario;
import com.ierwinx.escuelita.repositories.UsuarioRepository;

import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;

@Component
public class CrearAdministrador implements ApplicationRunner {
    
    private final UsuarioRepository usuarioRepository;
    private final PasswordEncoder codificador;

    public CrearAdministrador(UsuarioRepository usuarioRepository, PasswordEncoder codificador) {
        this.usuarioRepository = usuarioRepository;
        this.codificador = codificador;
    }

    @Override
    public void run(ApplicationArguments args) throws Exception {
        String correo = "sharon@gmail.com";
        String correo2 = "ierwinx@gmail.com";
        if (usuarioRepository.findByCorreo(correo).isPresent() && usuarioRepository.findByCorreo(correo2).isPresent()) {
            return;
        }
        Usuario usuario = new Usuario(correo, "Sharon", codificador.encode("Qwerty02@"),  Rol.USUARIO);
        Usuario admin = new Usuario(correo2, "Erwin", codificador.encode("Qwerty01@"),  Rol.ADMIN);
        usuarioRepository.save(admin);
        usuarioRepository.save(usuario);
    }

}
