package pe.gob.serfor.mcsniffs.dto.planmanejo;

import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;

@Getter
@Setter
public class InventarioCensoForestalInvRptResponse {
    public String TX_NOMBRE_COMUN;
    public String TX_NOMBRE_CIENTIFICO;
    public Integer N_ARBOLES;
    public Integer APROVECHABLES;
    public BigDecimal VOLUMEN_APROVECHABLE;
    public Integer SEMILLEROS;

}
