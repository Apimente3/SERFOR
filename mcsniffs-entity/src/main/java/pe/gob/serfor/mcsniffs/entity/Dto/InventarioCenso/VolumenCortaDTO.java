package pe.gob.serfor.mcsniffs.entity.Dto.InventarioCenso;

import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;

@Getter
@Setter
public class VolumenCortaDTO {

    private Integer idInventariocensoForestal; //NU_ID_INVENTARIOCENSO_FORESTAL;
    private Integer idParcela; // NU_ID_PARCELA;
    private String parcela; // TX_PARCELA;
    private BigDecimal areaParcela; // AREA_PARCELA;
    private String frenteCorta; //FRENTE_CORTA;
    private Integer idFrenteCorta; //ID_FRENTE_CORTA;
    private BigDecimal areaFrenteCorta; //AREA_FRENTE_CORTA;

}
