package edu.pe.vallegrande.AuthenticationService.config;

import jakarta.annotation.PostConstruct;
import org.springframework.context.annotation.Configuration;

import java.time.ZoneId;
import java.util.TimeZone;

/**
 * Configuración de zona horaria para la aplicación
 * Establece la zona horaria por defecto a America/Lima (Perú)
 */
@Configuration
public class TimeZoneConfig {

    @PostConstruct
    public void init() {
        // Establecer zona horaria por defecto de la JVM
        TimeZone.setDefault(TimeZone.getTimeZone("America/Lima"));
        System.setProperty("user.timezone", "America/Lima");
        
        System.out.println("✅ Zona horaria configurada: " + ZoneId.systemDefault());
        System.out.println("✅ TimeZone: " + TimeZone.getDefault().getID());
    }
}
