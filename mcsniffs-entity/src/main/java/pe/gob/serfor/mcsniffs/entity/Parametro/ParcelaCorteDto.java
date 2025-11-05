package pe.gob.serfor.mcsniffs.entity.Parametro;

import java.util.List;

import lombok.Data;
import pe.gob.serfor.mcsniffs.entity.TipoBosqueEntity;

@Data
public class ParcelaCorteDto {
    private Integer id;
    private String numArbolesPC;
    private String  volumenPC;
    private String descripcion;
    private Double area;
    private List<TipoBosqueEntity> tipoBosques;

}
