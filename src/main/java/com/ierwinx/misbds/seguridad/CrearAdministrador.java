package com.ierwinx.misbds.seguridad;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import com.ierwinx.misbds.entities.Rol;
import com.ierwinx.misbds.entities.Usuario;
import com.ierwinx.misbds.repositories.UsuarioRepository;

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
        String correo = "ierwinx@gmail.com";
        if (usuarioRepository.findByCorreo(correo).isPresent()) {
            return;
        }
        Usuario admin = new Usuario(correo, "Erwin Luz Leon", codificador.encode("Qwerty01@"),  Rol.ADMIN);
        usuarioRepository.save(admin);
    }

}
