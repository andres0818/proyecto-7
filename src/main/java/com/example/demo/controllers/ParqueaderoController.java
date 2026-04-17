package com.example.demo.controllers;

import com.example.demo.entities.Cajon;
import com.example.demo.entities.Ticket;
import com.example.demo.repositories.CajonRepository;
import com.example.demo.services.ParqueaderoService;
import lombok.Data;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api")
public class ParqueaderoController {

    @Autowired
    private ParqueaderoService parqueaderoService;

    @Autowired
    private CajonRepository cajonRepository;

    @Data
    public static class TicketRequest {
        private String placa;
        private String tipoVehiculo;
        private Long cajonId;
    }

    @GetMapping("/cajones")
    public List<Cajon> listarCajones() {
        return cajonRepository.findAll();
    }

    @PostMapping("/tickets/entrada")
    public ResponseEntity<Ticket> registrarEntrada(@RequestBody TicketRequest request) {
        Ticket ticket = parqueaderoService.crearTicket(
                request.getPlaca(), 
                request.getTipoVehiculo(), 
                request.getCajonId());
        return ResponseEntity.ok(ticket);
    }

    @PostMapping("/tickets/salida/{placa}")
    public ResponseEntity<Ticket> registrarSalida(@PathVariable String placa) {
        Ticket ticket = parqueaderoService.registrarSalida(placa);
        return ResponseEntity.ok(ticket);
    }
}
