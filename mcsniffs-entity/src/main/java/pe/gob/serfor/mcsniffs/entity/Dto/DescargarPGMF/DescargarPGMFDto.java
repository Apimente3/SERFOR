package pe.gob.serfor.mcsniffs.entity.Dto.DescargarPGMF;

import java.io.Serializable;
import java.util.List;

import lombok.Getter;
import lombok.Setter;
import pe.gob.serfor.mcsniffs.entity.AuditoriaEntity;

@Getter
@Setter
public class DescargarPGMFDto extends  AuditoriaEntity implements Serializable {
    private Integer idPlanManejo;
    private List<DivisionAdministrativa> listaDivision;


    @Getter
    @Setter
    public static class DivisionAdministrativa{

        private String division;
        private Double  area;
    }
}
