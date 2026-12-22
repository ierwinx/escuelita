package com.ierwinx.escuelita.configs;

import org.apache.catalina.connector.Connector;
import org.apache.tomcat.util.descriptor.web.SecurityCollection;
import org.apache.tomcat.util.descriptor.web.SecurityConstraint;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.tomcat.servlet.TomcatServletWebServerFactory;
import org.springframework.boot.web.server.WebServerFactoryCustomizer;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

@Component
@Profile("https")
public class RedireccionHttps implements WebServerFactoryCustomizer<TomcatServletWebServerFactory> {
    
    private final int puertoHttp;
    private final int puertoHttps;

    public RedireccionHttps(@Value("${escuelita.puerto-http}") int puertoHttp, @Value("${server.port}") int puertoHttps) {
        this.puertoHttp = puertoHttp;
        this.puertoHttps = puertoHttps;
    }

    @Override
    public void customize(TomcatServletWebServerFactory factory) {
        Connector http = new Connector(TomcatServletWebServerFactory.DEFAULT_PROTOCOL);
        http.setPort(puertoHttp);
        http.setRedirectPort(puertoHttps);
        factory.addAdditionalConnectors(http);

        factory.addContextCustomizers(contexto -> {
            SecurityCollection todas = new SecurityCollection();
            todas.addPattern("/*");
            SecurityConstraint soloCifrado = new SecurityConstraint();
            soloCifrado.setUserConstraint("CONFIDENTIAL");
            soloCifrado.addCollection(todas);
            contexto.addConstraint(soloCifrado);
        });
    }



}
