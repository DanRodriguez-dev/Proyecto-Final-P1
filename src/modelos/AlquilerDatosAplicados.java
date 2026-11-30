package modelos;

import java.math.BigDecimal;

public record AlquilerDatosAplicados(BigDecimal valoracionDeMercadoAplicado, BigDecimal tarifaDiariaAplicada,
		BigDecimal seguroDiarioAplicado, BigDecimal porcentajeITBISAplicado, BigDecimal porcentajeDescuentoAplicado,
		BigDecimal factorPenalidadAplicado) {}
