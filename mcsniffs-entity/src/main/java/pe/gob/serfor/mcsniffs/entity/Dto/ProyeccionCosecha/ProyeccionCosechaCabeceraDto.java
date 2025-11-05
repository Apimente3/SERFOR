package pe.gob.serfor.mcsniffs.entity.Dto.ProyeccionCosecha;

import lombok.Data;

import java.math.BigDecimal;
import java.util.List;
@Data
public class ProyeccionCosechaCabeceraDto {

    String claseDiametrica;
    Integer anios;
    BigDecimal nHa;
    List<ProyeccionCosechaDetalleDto> detalle;
}
