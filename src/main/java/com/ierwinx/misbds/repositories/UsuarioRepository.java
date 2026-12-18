package com.ierwinx.misbds.repositories;

import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

import com.ierwinx.misbds.entities.Usuario;

public interface UsuarioRepository extends JpaRepository<Usuario, Long> {
    
    Optional<Usuario> findByCorreo(String correo);

}
