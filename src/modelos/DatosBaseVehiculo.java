package modelos;

import java.math.BigDecimal;

public record DatosBaseVehiculo(String matricula, String marca, String modelo, int anioLanzamiento, double kilometraje,
		BigDecimal valoracionDeMercado, EstadoVehiculoEnum estado, TransmisionVehiculoEnum tipoTransmision
) {}
