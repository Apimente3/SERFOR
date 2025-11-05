package pe.gob.serfor.mcsniffs.entity.Dto.PlanManejo;

import java.util.List;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import pe.gob.serfor.mcsniffs.entity.TipoBosqueEntity;
import pe.gob.serfor.mcsniffs.entity.espacial.GeometriaEntity;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class FrenteCortaDto {
    private Integer id;
    private String descripcion;
    private Double area;
    private List<TipoBosqueEntity> tipoBosques;
    private GeometriaEntity geometria;
	List<GeometriaEntity> geometrias;
}
