package pe.gob.serfor.mcsniffs.entity.Dto.ProyeccionCosecha;

import java.math.BigDecimal;

import lombok.Data;

@Data
public class ProyeccionCosechaDetalleDto {
    Integer anio;
    Double valor;
    BigDecimal cosecha;
    BigDecimal arbolesCor,arbolesSem;
}
