package pe.gob.serfor.mcsniffs.entity.Dto.InventarioCenso;

import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.util.List;

@Getter
@Setter
public class ResultadoInventarioAnexo3DTO {
    private BigDecimal sumaTotalAreaVP;
    private BigDecimal sumaTotalTipoBosqueVP;

    private BigDecimal sumaTotalN10a15VP;
    private BigDecimal sumaTotalN15a20VP;
    private BigDecimal sumaTotalN10a20VP;
    private BigDecimal sumaTotalN20a30VP;
    private BigDecimal sumaTotalN30a40VP;
    private BigDecimal sumaTotalN40a50VP;
    private BigDecimal sumaTotalN50a60VP;
    private BigDecimal sumaTotalN60a70VP;
    private BigDecimal sumaTotalN70a80VP;
    private BigDecimal sumaTotalN80a90VP;
    private BigDecimal sumaTotalN70amasVP;
    private BigDecimal sumaTotalN90amasVP;

    private BigDecimal sumaTotalAB10a15VP;
    private BigDecimal sumaTotalAB15a20VP;
    private BigDecimal sumaTotalAB10a20VP;
    private BigDecimal sumaTotalAB20a30VP;
    private BigDecimal sumaTotalAB30a40VP;
    private BigDecimal sumaTotalAB40a50VP;
    private BigDecimal sumaTotalAB50a60VP;
    private BigDecimal sumaTotalAB60a70VP;
    private BigDecimal sumaTotalAB70a80VP;
    private BigDecimal sumaTotalAB80a90VP;
    private BigDecimal sumaTotalAB70amasVP;
    private BigDecimal sumaTotalAB90amasVP;


    private BigDecimal sumaTotalV10a20VP;
    private BigDecimal sumaTotalV20a30VP;
    private BigDecimal sumaTotalV30a40VP;
    private BigDecimal sumaTotalV40a50VP;
    private BigDecimal sumaTotalV50a60VP;
    private BigDecimal sumaTotalV60a70VP;
    private BigDecimal sumaTotalV70a80VP;
    private BigDecimal sumaTotalV80a90VP;
    private BigDecimal sumaTotalV70amasVP;
    private BigDecimal sumaTotalV90amasVP;

    private BigDecimal sumaTotalNHAVP;
    private BigDecimal sumaTotalABHAVP;
    private BigDecimal sumaTotalVHAVP;
    private BigDecimal sumaTotalNTipoBosqueVP;
    private BigDecimal sumaTotalABTipoBosqueVP;
    private BigDecimal sumaTotalVTipoBosqueVP;

    private List<InventarioForestalAnexo3DTO> inventarioForestalAnexo3;
}
