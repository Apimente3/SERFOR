package pe.gob.serfor.mcsniffs.dto.planmanejo;

import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.util.List;

@Getter
@Setter
public class ResumenCenso {
    String parcela;
    String codigoEspecie;
    Integer idNombreCientifico;
    Integer idNombreComun;
    Integer CantidadPotencial;
    Integer CantidadFustal;
    Double porcentajePotencial;
    Double porcentajeFustal;
    String nombreComun;
    String nombreCientifico;
    List<ResumenCenso> resumen;
}
