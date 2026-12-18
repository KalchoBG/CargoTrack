package com.cargotrack;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * CargoTrack – Информационна система за спедиторска фирма.
 *
 * Главен клас на Spring Boot приложението.
 */
@SpringBootApplication
public class CargoTrackApplication {

    public static void main(String[] args) {
        SpringApplication.run(CargoTrackApplication.class, args);
    }
}
