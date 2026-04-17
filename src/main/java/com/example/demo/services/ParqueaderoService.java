package com.example.demo.services;

import com.example.demo.entities.Cajon;
import com.example.demo.entities.Ticket;
import com.example.demo.entities.Vehiculo;
import com.example.demo.repositories.CajonRepository;
import com.example.demo.repositories.TicketRepository;
import com.example.demo.repositories.VehiculoRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Duration;
import java.time.LocalDateTime;

@Service
public class ParqueaderoService {

    @Autowired
    private VehiculoRepository vehiculoRepository;

    @Autowired
    private CajonRepository cajonRepository;

    @Autowired
    private TicketRepository ticketRepository;

    private static final double PRECIO_HORA_CARRO = 5000.0;
    private static final double PRECIO_HORA_MOTO = 2000.0;

    @Transactional
    public Ticket crearTicket(String placa, String tipoVehiculo, Long cajonId) {
        // Buscar o crear vehículo
        Vehiculo vehiculo = vehiculoRepository.findByPlaca(placa)
                .orElseGet(() -> {
                    Vehiculo nuevo = new Vehiculo();
                    nuevo.setPlaca(placa);
                    nuevo.setTipo(tipoVehiculo);
                    return vehiculoRepository.save(nuevo);
                });

        Cajon cajon = cajonRepository.findById(cajonId)
                .orElseThrow(() -> new RuntimeException("Cajón no encontrado"));

        if (cajon.isOcupado()) {
            throw new RuntimeException("El cajón ya está ocupado");
        }

        // Regla 1: Validar que el tipo de vehículo coincida con el tipo de cajón
        if (!vehiculo.getTipo().equalsIgnoreCase(cajon.getTipo())) {
            throw new RuntimeException("El tipo de vehículo (" + vehiculo.getTipo() + 
                ") no coincide con el tipo de cajón (" + cajon.getTipo() + ")");
        }

        // Regla 2: Cambiar el estado del cajón a ocupado = true al crear el ticket
        cajon.setOcupado(true);
        cajonRepository.save(cajon);

        Ticket ticket = new Ticket();
        ticket.setVehiculo(vehiculo);
        ticket.setCajon(cajon);
        ticket.setHoraEntrada(LocalDateTime.now());
        
        return ticketRepository.save(ticket);
    }

    @Transactional
    public Ticket registrarSalida(String placa) {
        Ticket ticket = ticketRepository.findByVehiculoPlacaAndHoraSalidaIsNull(placa)
                .orElseThrow(() -> new RuntimeException("No hay un ticket activo para este vehículo"));

        ticket.setHoraSalida(LocalDateTime.now());

        // Regla 3: Calcular el valor basándose en la diferencia de horas
        Duration duracion = Duration.between(ticket.getHoraEntrada(), ticket.getHoraSalida());
        long minutos = duracion.toMinutes();

        // Regla 4: Si el tiempo es menor a 15 minutos, el valor debe ser $0 (tiempo de gracia)
        if (minutos < 15) {
            ticket.setValorPagado(0);
        } else {
            double precioHora = ticket.getVehiculo().getTipo().equalsIgnoreCase("Carro") ? 
                                PRECIO_HORA_CARRO : PRECIO_HORA_MOTO;
            
            // Calculamos por horas (fracción de hora cuenta como hora completa o proporcional)
            // Para simplicidad: proporcional por minutos
            double valor = (minutos / 60.0) * precioHora;
            ticket.setValorPagado(Math.round(valor));
        }

        // Regla 5: Liberar el cajón (ocupado = false) solo tras confirmar el pago (al registrar salida)
        Cajon cajon = ticket.getCajon();
        cajon.setOcupado(false);
        cajonRepository.save(cajon);

        return ticketRepository.save(ticket);
    }
}
