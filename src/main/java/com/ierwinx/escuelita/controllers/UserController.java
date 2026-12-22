package com.ierwinx.escuelita.controllers;

import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.RestController;

import com.ierwinx.escuelita.repositories.UsuarioRepository;
import org.springframework.web.bind.annotation.GetMapping;


@RestController
public class UserController {

    private final UsuarioRepository usuarioRepository;

    public UserController(UsuarioRepository usuarioRepository) {
        this.usuarioRepository = usuarioRepository;
    }
    
    @GetMapping("/usuario/getName")
    public String getUSerName(Authentication authentication) {
        var usuario = usuarioRepository.findByCorreo(authentication.getName()).orElseThrow();
        return usuario.getNombre();
    }

}
