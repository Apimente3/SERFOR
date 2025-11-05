package pe.gob.serfor.mcsniffs.entity.Dto.PlanManejo;

import java.util.Map;

import lombok.Data;
import pe.gob.serfor.mcsniffs.entity.BaseEntity;

@Data
public class PlanManejoGeometriaParcelaCortaResponse extends BaseEntity{
    private Integer idPlanManejoGeometria;
    private Integer idPlanManejoGeometriaPadre;
    private String nombreCapa;
    private Double area;
    private String bloqueQuinquenal;
    private String parcelaCorta;
    private String propiedad;
    private String seleccionado;
    private Integer idPlanManejo;
    private Integer idPlanManejoPadre;
    private Integer nroAnio;
    private Boolean tieneFrenteCorta;

    private Map<String, Object> geoJson;
}
