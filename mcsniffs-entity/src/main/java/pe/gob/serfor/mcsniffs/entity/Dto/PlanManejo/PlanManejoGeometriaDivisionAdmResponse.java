package pe.gob.serfor.mcsniffs.entity.Dto.PlanManejo;

import java.util.List;

import lombok.Data;
import pe.gob.serfor.mcsniffs.entity.TipoBosqueEntity;
import pe.gob.serfor.mcsniffs.entity.Parametro.ParcelaCorteDto;

@Data
public class PlanManejoGeometriaDivisionAdmResponse {
    private String nombre;
    private List<TipoBosqueEntity> tipoBosque;
    private List<ParcelaCorteDto> parcela;
    
}
