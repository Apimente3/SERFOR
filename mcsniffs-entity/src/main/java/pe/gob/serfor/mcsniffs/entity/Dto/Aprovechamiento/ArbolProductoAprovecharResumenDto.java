package pe.gob.serfor.mcsniffs.entity.Dto.Aprovechamiento;

import lombok.Data;

@Data
public class ArbolProductoAprovecharResumenDto {
    Integer id;
    Double volumen;
    String nombreComun;
    String nombreCientifico;
    Double cantidad;
}
