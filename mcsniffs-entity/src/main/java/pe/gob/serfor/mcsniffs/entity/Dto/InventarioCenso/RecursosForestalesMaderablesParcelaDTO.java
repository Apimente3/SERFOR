package pe.gob.serfor.mcsniffs.entity.Dto.InventarioCenso;

import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.util.List;

@Getter
@Setter
public class RecursosForestalesMaderablesParcelaDTO {
    private Integer idPlanManejo;
    private String idParcela;
    private String parcela;
    private BigDecimal areaParcela;
    private List<RecursosForestalesMaderablesParcelaDetalleDTO> recursosForestalesMaderablesParcelaDetalles;

    private BigDecimal totalN30a40;
    private BigDecimal totalN40a50;
    private BigDecimal totalN50a60;
    private BigDecimal totalN60a70;
    private BigDecimal totalN70a80;
    private BigDecimal totalN80a90;
    private BigDecimal totalN90amas;
    private BigDecimal totalNarboles;
    private BigDecimal totalNarbolesHa;

    private BigDecimal totalV30a40;
    private BigDecimal totalV40a50;
    private BigDecimal totalV50a60;
    private BigDecimal totalV60a70;
    private BigDecimal totalV70a80;
    private BigDecimal totalV80a90;
    private BigDecimal totalV90amas;
    private BigDecimal totalVolumen;
    private BigDecimal totalVolumenHa;
}
