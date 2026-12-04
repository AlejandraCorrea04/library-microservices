package com.example.eureka;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.netflix.eureka.server.EnableEurekaServer;

/**
 * Servidor de registro y descubrimiento de servicios (Eureka).
 * Corre en el puerto 8761 y expone el dashboard en http://localhost:8761.
 */
// @SpringBootApplication: anotación compuesta que marca la clase como clase principal
// de una aplicación Spring Boot. Habilita el auto-escaneo de componentes y la
// configuración automática. Es el punto de entrada del servicio.
@SpringBootApplication
// @EnableEurekaServer: convierte esta aplicación en un servidor Eureka capaz de
// registrar servicios, recibir heartbeats y exponer el dashboard web de instancias.
@EnableEurekaServer
public class EurekaServerApplication {

    public static void main(String[] args) {
        SpringApplication.run(EurekaServerApplication.class, args);
    }
}
