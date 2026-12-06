package co.piieel.ventas.dto;

import java.math.BigDecimal;
import java.time.YearMonth;

/** Los saldos son los de hoy; los ingresos y egresos, los del mes consultado (la base no cuenta como ingreso). */
public record ResumenCajaResponse(YearMonth mes, BigDecimal saldoTotal, BigDecimal saldoEfectivo,
                                  BigDecimal saldoBancolombia, BigDecimal ingresosMes, BigDecimal egresosMes) {
}
