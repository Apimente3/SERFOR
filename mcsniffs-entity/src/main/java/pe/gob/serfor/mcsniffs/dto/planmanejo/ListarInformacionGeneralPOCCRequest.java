package pe.gob.serfor.mcsniffs.dto.planmanejo;

import lombok.Data;

@Data
public class ListarInformacionGeneralPOCCRequest {
    private String codigoProceso;
    private Integer idInformacionGeneralDema;
    private Integer idPlanManejo;
}
