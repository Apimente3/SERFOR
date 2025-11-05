package pe.gob.serfor.mcsniffs.entity.Dto.InventarioCenso;

import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.util.List;

@Getter
@Setter
public class InventarioForestalAnexo3DTO {
    private Integer idPlanManejo; //ID_PLAN_MANEJO
    private Integer idBloque;// ID_BLOQUE
    private String txBloque;// TX_BLOQUE
    private Integer idTipoBosque;// NU_ID_TIPO_BOSQUE
    private BigDecimal areaBloque;
    private String txTipoBosque;
    private BigDecimal areaTipoBosque;
    private String nombreBloque;
    private List<InventarioForestalAnexo3DetalleDTO> listInventarioForestalAnexo3DetalleDTO;

}

