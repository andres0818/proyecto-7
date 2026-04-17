package com.example.demo.config;

import com.example.demo.entities.Cajon;
import com.example.demo.repositories.CajonRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

@Component
public class DataInitializer implements CommandLineRunner {

    @Autowired
    private CajonRepository cajonRepository;

    @Override
    public void run(String... args) throws Exception {
        if (cajonRepository.count() == 0) {
            cajonRepository.save(new Cajon(null, "C01", "Carro", false, null));
            cajonRepository.save(new Cajon(null, "C02", "Carro", false, null));
            cajonRepository.save(new Cajon(null, "M01", "Moto", false, null));
            cajonRepository.save(new Cajon(null, "M02", "Moto", false, null));
            System.out.println("Base de datos inicializada con cajones de prueba.");
        }
    }
}
