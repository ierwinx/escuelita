package com.ierwinx.escuelita.services;

import org.springframework.mail.MailSendException;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;
import org.thymeleaf.TemplateEngine;
import org.thymeleaf.context.Context;

import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;

@Service
public class CorreoService {

    private final JavaMailSender cartero;
    private final TemplateEngine plantillas;

    public CorreoService(JavaMailSender cartero, TemplateEngine plantillas) {
        this.cartero = cartero;
        this.plantillas = plantillas;
    }

    public void felicitar(String nombre) throws MessagingException {
        // Llena templates/correos/felicidades.html con los datos
        Context datos = new Context();
        datos.setVariable("nombre", nombre);
        String html = plantillas.process("correos/felicidades", datos);

        MimeMessage mensaje = cartero.createMimeMessage();
        try {
            MimeMessageHelper ayudante = new MimeMessageHelper(mensaje, "UTF-8");
            ayudante.setFrom("ierwinx@gmail.com");
            ayudante.setTo("ierwinx@me.com");
            ayudante.setSubject("Feliz cumpleaños");
            ayudante.setText(html, true);   // true: el contenido es HTML
        } catch (MessagingException e) {
            throw new MailSendException("No se pudo armar el correo", e);
        }
        cartero.send(mensaje);
    }

}
