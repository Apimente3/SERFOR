package pe.gob.serfor.mcsniffs.entity.Dto.PlanManejo;

import lombok.Data;
import pe.gob.serfor.mcsniffs.entity.BaseEntity;
import pe.gob.serfor.mcsniffs.entity.espacial.GeometriaEntity;

@Data
public class OrdenamientoDto extends BaseEntity{
    private Integer idPlanManejoGeometria;
    private Integer idPlanManejoGeometriaPadre;
    private String nombreCapa;
    private String colorCapa;
    private Double area;
    private GeometriaEntity geometria;
    private GeometriaEntity geometriaIntersectada;  
}
