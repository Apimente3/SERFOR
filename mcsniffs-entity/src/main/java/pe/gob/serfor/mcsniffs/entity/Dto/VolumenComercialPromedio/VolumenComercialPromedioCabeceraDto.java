package pe.gob.serfor.mcsniffs.entity.Dto.VolumenComercialPromedio;

import lombok.Data;

import java.util.List;

@Data
public class VolumenComercialPromedioCabeceraDto {
    String bloquequinquenal;
    Double toTalAreaHa;
    String bloque;
    List<VolumenComercialPromedioDetalleDto> detalle;
    List<VolumenComercialPromedioEspecieDto> listEspecie;
}
