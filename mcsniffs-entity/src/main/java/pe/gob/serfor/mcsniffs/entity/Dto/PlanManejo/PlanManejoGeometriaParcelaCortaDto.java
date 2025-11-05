package pe.gob.serfor.mcsniffs.entity.Dto.PlanManejo;

import java.util.List;
import java.util.Map;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import pe.gob.serfor.mcsniffs.entity.BaseEntity;
import pe.gob.serfor.mcsniffs.entity.espacial.GeometriaEntity;
import pe.gob.serfor.mcsniffs.entity.planmanejo.DocumentoDetalleEntity;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class PlanManejoGeometriaParcelaCortaDto extends BaseEntity{
    private Integer idPlanManejoGeometria;
    private Integer idPlanManejoGeometriaPadre;
    private String nombreCapa;
    private String geometria2;
    private Double area;
    private String bloqueQuinquenal;
    private String parcelaCorta;
    private String propiedad;
    private String seleccionado;
    private Integer idPlanManejo;
    private Integer idPlanManejoPadre;
    private Integer nroAnio;
    private Boolean tieneFrenteCorta;

    private GeometriaEntity geometria;
	List<GeometriaEntity> geometrias;
}
