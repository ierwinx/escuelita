package com.ierwinx.escuelita.services;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.DirectoryStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Locale;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.FileSystemResource;
import org.springframework.core.io.Resource;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;

import jakarta.persistence.EntityNotFoundException;
import com.ierwinx.escuelita.entities.Alumno;
import com.ierwinx.escuelita.models.AlumnoModel;
import com.ierwinx.escuelita.repositories.AlumnoRepository;

@Service
public class AlumnoService {
    
    private static final String NOMBRE_FOTO = "profilefoto";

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

    // Guarda la foto en <directorio>/<id>/profilefoto.<formato>, reemplazando la anterior
    private String guardarFoto(MultipartFile foto, Long id) {

        if (foto == null || foto.isEmpty()) {
            return null;
        }

        String formato = StringUtils.getFilenameExtension(foto.getOriginalFilename());
        String nombreArchivo = formato == null ? NOMBRE_FOTO : NOMBRE_FOTO + "." + formato.toLowerCase(Locale.ROOT);
        Path carpeta = carpetaDe(id);

        try {
            Files.createDirectories(carpeta);
            foto.transferTo(carpeta.resolve(nombreArchivo));
            borrarOtrosFormatos(carpeta, nombreArchivo);
        } catch (IOException e) {
            throw new UncheckedIOException("No se pudo guardar la foto en " + carpeta, e);
        }

        return directorio + "/" + id + "/" + nombreArchivo;
    }

    // Si antes había un .png y ahora se subió un .jpg, solo debe quedar el nuevo
    private void borrarOtrosFormatos(Path carpeta, String nombreActual) throws IOException {
        try (DirectoryStream<Path> fotos = Files.newDirectoryStream(carpeta, NOMBRE_FOTO + ".*")) {
            for (Path anterior : fotos) {
                if (!anterior.getFileName().toString().equalsIgnoreCase(nombreActual)) {
                    Files.delete(anterior);
                }
            }
        }
    }

    private Path carpetaDe(Long id) {
        return Path.of(directorio).toAbsolutePath().normalize().resolve(id.toString());
    }

    // Devuelve la foto guardada, o vacío si no tiene o si el archivo ya no existe
    public Optional<Resource> obtenerFoto(Long id) {
        return alumnoRepository.findById(id)
            .map(Alumno::getFoto)
            .filter(foto -> !foto.isBlank())
            .map(foto -> carpetaDe(id).resolve(Path.of(foto).getFileName()))
            .filter(Files::isRegularFile)
            .map(FileSystemResource::new);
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

    // Primero se guarda el alumno porque la carpeta de la foto lleva su id;
    // si la foto falla, la transacción deshace el alta
    @Transactional
    public Alumno guardar(AlumnoModel alumno) {
        Alumno alumno2 = new Alumno(alumno.nombre(), alumno.apellidos(), alumno.fechaNacimiento(), alumno.matricula(), alumno.grado(), alumno.grupo(), null);
        Alumno guardado = alumnoRepository.save(alumno2);
        guardado.setFoto(guardarFoto(alumno.foto(), guardado.getId()));
        return guardado;
    }

    public Alumno actualizar(AlumnoModel alumno, Long id) {
        Alumno alumnoExistente = alumnoRepository.findById(id).orElseThrow(() -> new EntityNotFoundException("Alumno no encontrado: " + id));
        alumnoExistente.setNombre(alumno.nombre());
        alumnoExistente.setApellidos(alumno.apellidos());
        alumnoExistente.setFechaNacimiento(alumno.fechaNacimiento());
        alumnoExistente.setMatricula(alumno.matricula());
        alumnoExistente.setGrado(alumno.grado());
        alumnoExistente.setGrupo(alumno.grupo());

        // Si no se eligió una foto nueva se conserva la que ya tenía
        String path = guardarFoto(alumno.foto(), id);
        if (path != null) {
            alumnoExistente.setFoto(path);
        }
        return alumnoRepository.save(alumnoExistente);
    }

    public void eliminar(Long id) {
        alumnoRepository.deleteById(id);
    }

    public List<Alumno> cumpleanosHoy() {
        return alumnoRepository.buscarCumpleanerosDeHoy();
    }

}
