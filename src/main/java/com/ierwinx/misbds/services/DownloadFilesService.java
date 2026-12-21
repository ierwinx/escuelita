package com.ierwinx.misbds.services;

import org.springframework.stereotype.Service;

import com.ierwinx.misbds.entities.Alumno;
import com.ierwinx.misbds.repositories.AlumnoRepository;

@Service
public class DownloadFilesService {

    private final AlumnoRepository alumnoRepository;

    public  DownloadFilesService(AlumnoRepository alumnoRepository) {
        this.alumnoRepository = alumnoRepository;
    }
    
    public String csv() {
        StringBuilder csv = new StringBuilder("id,nombre,apellidos,fecha nacimiento,grado,grupo,matricula\n");
        for (Alumno c : alumnoRepository.findAll()) {
            csv.append(String.join(",",
                campo(c.getId().toString()),
                campo(c.getNombre()),
                campo(c.getApellidos()),
                campo(c.getFechaNacimiento()),
                campo(String.valueOf(c.getGrado())),
                campo(c.getGrupo()),
                campo(c.getMatricula())
            )).append('\n');
        }
        return csv.toString();
    }

    private static String campo(String valor) {
        if (valor == null) {
            return "";
        }
        if (valor.contains(",") || valor.contains("\"") || valor.contains("\n")) {
            return "\"" + valor.replace("\"", "\"\"") + "\"";
        }
        return valor;
    }

}
