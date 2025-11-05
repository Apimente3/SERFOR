package pe.gob.serfor.mcsniffs.entity.Dto.PlanManejo;

import java.util.Map;

import lombok.Data;
import pe.gob.serfor.mcsniffs.entity.BaseEntity;

@Data
public class TipoBosquesResponse extends BaseEntity {
    private Integer id;
    private Short idTipoBosque;
    private String descripcion;
    private String region;
    private Double area;
    private Map<String, Object> geoJson;
    private Map<String, Object> geoJsonIntersectado;
}
