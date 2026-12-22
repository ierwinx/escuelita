package com.ierwinx.escuelita.services;

import java.io.ByteArrayOutputStream;

import org.openpdf.text.PageSize;
import org.openpdf.text.Paragraph;
import org.openpdf.text.pdf.PdfWriter;
import org.openpdf.text.Document;

import org.springframework.stereotype.Service;

import com.ierwinx.escuelita.entities.Alumno;
import com.ierwinx.escuelita.repositories.AlumnoRepository;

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

    public byte[] generarPdf() {
        ByteArrayOutputStream salida = new ByteArrayOutputStream();   // a dónde se escribe
        Document documento = new Document(PageSize.LETTER, 50, 50, 50, 60);   // tamaño y márgenes
        PdfWriter.getInstance(documento, salida);   // el documento se escribirá en "salida" como PDF
        documento.open();
        documento.add(new Paragraph("Hola"));   // contenido
        documento.close();   // termina el PDF
        return salida.toByteArray();
    }

}
