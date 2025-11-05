package pe.gob.serfor.mcsniffs.dto.planmanejo;

import java.io.Serializable;

import lombok.Data;

@Data
public class GeometriaEspacialRequest implements Serializable {
    private Integer idPlanManejoGeometria;
    private Integer idPlanManejo;
    private String tipoGeometria;
    private String codigoGeometria;
    private String codigoSeccion;
    private String codigoSubSeccion;
}
