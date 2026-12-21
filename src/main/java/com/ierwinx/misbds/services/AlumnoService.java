package com.ierwinx.misbds.services;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import jakarta.persistence.EntityNotFoundException;
import com.ierwinx.misbds.entities.Alumno;
import com.ierwinx.misbds.models.AlumnoModel;
import com.ierwinx.misbds.repositories.AlumnoRepository;

@Service
public class AlumnoService {
    
    private final AlumnoRepository alumnoRepository;

    @Value("${alumnos.fotos}")
    private String directorio;

    public AlumnoService(AlumnoRepository alumnoRepository) {
        this.alumnoRepository = alumnoRepository;
    }

    public Page<Alumno> getAllAlumnosPaginado(Pageable paginacion) {
        //return alumnoRepository.findAll(PageRequest.of(pagina, 10));
        return alumnoRepository.findAll(paginacion);
    }

    public List<Alumno> getAllAlumnos() {
        return alumnoRepository.findAll();
    }

    public List<Alumno> obtenerPorGurpoA() {
        return alumnoRepository.findByGradoAndGrupo("3", "A");
    }

    public int contadorAlumnos() {
        return alumnoRepository.contarAlumnosporgrupo();
    }

    private String guardar(MultipartFile foto) throws IOException {

        if (foto == null || foto.isEmpty()) {
            return null;
        }

        Path carpeta = Path.of(directorio).toAbsolutePath().normalize();

        Files.createDirectories(carpeta);

        String extension = "";

        String nombreOriginal = foto.getOriginalFilename();

        if (nombreOriginal != null && nombreOriginal.contains(".")) {
            extension = nombreOriginal.substring(
                nombreOriginal.lastIndexOf(".")
            );
        }

        String nombreArchivo = UUID.randomUUID() + extension;

        Path destino = carpeta.resolve(nombreArchivo).normalize();

        foto.transferTo(destino);

        return directorio + "/" + nombreArchivo;
    }

    public AlumnoModel obtenerporID(Long id) {
        Alumno alumnoEncontrado = alumnoRepository.findById(id)
            .orElseThrow(() -> new EntityNotFoundException("Alumno no encontrado: " + id));
        return new AlumnoModel(
            alumnoEncontrado.getNombre(),
            alumnoEncontrado.getApellidos(),
            alumnoEncontrado.getFechaNacimiento(),
            alumnoEncontrado.getMatricula(),
            alumnoEncontrado.getGrado(),
            alumnoEncontrado.getGrupo(),
            null
        );
    }

    public Alumno guardar(AlumnoModel alumno) {
        String path = "";

            try {
                path = guardar(alumno.foto());
            } catch (IOException e) {
                IO.println("Error al guardar " + e.getMessage());
            }

        Alumno alumno2 = new Alumno(alumno.nombre(), alumno.apellidos(), alumno.fechaNacimiento(), alumno.matricula(), alumno.grado(), alumno.grupo(), path);
        return alumnoRepository.save(alumno2);
    }

    public Alumno actualizar(AlumnoModel alumno, Long id) {
        Alumno alumnoExistente = alumnoRepository.findById(id).orElseThrow(() -> new EntityNotFoundException("Alumno no encontrado: " + id));
        alumnoExistente.setNombre(alumno.nombre());
        alumnoExistente.setApellidos(alumno.apellidos());
        alumnoExistente.setFechaNacimiento(alumno.fechaNacimiento());
        alumnoExistente.setMatricula(alumno.matricula());
        alumnoExistente.setGrado(alumno.grado());
        alumnoExistente.setGrupo(alumno.grupo());
        return alumnoRepository.save(alumnoExistente);
    }

    public void eliminar(Long id) {
        alumnoRepository.deleteById(id);
    }

}
