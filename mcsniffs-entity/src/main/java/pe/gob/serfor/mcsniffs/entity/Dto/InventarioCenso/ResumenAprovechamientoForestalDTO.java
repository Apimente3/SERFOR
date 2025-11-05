package pe.gob.serfor.mcsniffs.entity.Dto.InventarioCenso;

import java.math.BigDecimal;

import lombok.Data;

@Data
public class ResumenAprovechamientoForestalDTO {
    private Integer totalArbolesMaderableAprovechar;
    private Integer totalArbolMaderableSemillero ;
    private Double totalVolumenMaderable;

    private Integer totalArbolesNoMaderableAprovechar;
    private Integer totalArbolNoMaderableSemillero;
    private String volumenNoMaderable;
}
