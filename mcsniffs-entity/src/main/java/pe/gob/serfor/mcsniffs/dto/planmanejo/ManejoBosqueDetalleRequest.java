package pe.gob.serfor.mcsniffs.dto.planmanejo;

import lombok.Data;

@Data
public class ManejoBosqueDetalleRequest {
    private Integer idManejoBosque;
    private Integer idPlanManejo;
    private String codigoGeneral;
    private String codigoGeneralDet;
    private String subCodigoGeneral;
    private String subCodigoGeneralDet;
    private Integer dapCmIni;
    private Integer dapCmFin;
}
