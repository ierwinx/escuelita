package com.ierwinx.escuelita.repositories;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import com.ierwinx.escuelita.entities.Alumno;

public interface AlumnoRepository extends JpaRepository<Alumno, Long> {

    //busquedas mas rebuscadas pero sin meter querys
    List<Alumno> findByGradoAndGrupo(String grado, String grupo);

    //busqueda con querys para algo muy personalizado, se puede hacer de la otra fora pero es para ejemplificar
    @Query(value = "SELECT count(*) FROM alumnos where grupo = 'B'", nativeQuery = true)
    int contarAlumnosporgrupo();

    @Query(value = """
        SELECT *
        FROM alumnos
        WHERE TO_CHAR(TO_DATE(fecha_nacimiento, 'YYYY-MM-DD'), 'MM-DD')
              = TO_CHAR(CURRENT_DATE, 'MM-DD')
        """, nativeQuery = true)
    List<Alumno> buscarCumpleanerosDeHoy();

}
