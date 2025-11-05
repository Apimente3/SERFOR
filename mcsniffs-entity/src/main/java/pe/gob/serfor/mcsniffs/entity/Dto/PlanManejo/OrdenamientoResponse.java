package pe.gob.serfor.mcsniffs.entity.Dto.PlanManejo;

import java.util.Map;

import lombok.Data;
import pe.gob.serfor.mcsniffs.entity.BaseEntity;

@Data
public class OrdenamientoResponse extends BaseEntity{
    private Integer idPlanManejoGeometria;
    private Integer idPlanManejoGeometriaPadre;
    private String nombreCapa;
    private String colorCapa;
    private Double area;
    private Map<String, Object> geoJson;
    private Map<String, Object> geoJsonIntersectado;
}
