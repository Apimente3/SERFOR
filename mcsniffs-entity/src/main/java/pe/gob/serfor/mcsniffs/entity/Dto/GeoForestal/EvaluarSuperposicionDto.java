package pe.gob.serfor.mcsniffs.entity.Dto.GeoForestal;

import java.math.BigDecimal;
import java.util.List;

import lombok.Data;

@Data
public class EvaluarSuperposicionDto {
    private Integer idServicioWeb;
    private String ubigeo;
    private Integer tipoProcesoTH;
    private Double superficieAprobada;
    private String zona;
    private List<List<List<BigDecimal>>> coordenadas;
}
