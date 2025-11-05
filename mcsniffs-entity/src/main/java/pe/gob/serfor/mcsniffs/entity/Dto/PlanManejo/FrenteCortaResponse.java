package pe.gob.serfor.mcsniffs.entity.Dto.PlanManejo;

import java.util.List;
import java.util.Map;

import lombok.Data;
import pe.gob.serfor.mcsniffs.entity.BaseEntity;

@Data
public class FrenteCortaResponse extends BaseEntity {
    private Integer id;
    private String descripcion;
    private Double area;
    private Map<String, Object> geoJson;
    private List<TipoBosquesResponse> tipoBosques;
}
