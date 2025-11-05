package pe.gob.serfor.mcsniffs.entity.Dto.InventarioCenso;

import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.util.List;

@Getter
@Setter
public class ResultadoVolumenCortaDTO {
    private List<VolumenCortaDTO> volumenCortaList;
    private List<VolumenCortaDetalleDTO> volumenCortaDetalleList;
    private BigDecimal areaTotal;
    private Integer totalArbolesParcela1;
    private BigDecimal totalVolumenParcela1;
    private Integer totalArbolesParcela2;
    private BigDecimal totalVolumenParcela2;
    private Integer totalArbolesParcela3;
    private BigDecimal totalVolumenParcela3;

    private Integer totalArboles;
    private BigDecimal totalVolumen;

    private Integer totalArbolesParcela1FC1;
    private BigDecimal totalVolumenParcela1FC1;
    private Integer totalArbolesParcela1FC2;
    private BigDecimal totalVolumenParcela1FC2;
    private Integer totalArbolesParcela1FC3;
    private BigDecimal totalVolumenParcela1FC3;

    private Integer totalArbolesParcela2FC1;
    private BigDecimal totalVolumenParcela2FC1;
    private Integer totalArbolesParcela2FC2;
    private BigDecimal totalVolumenParcela2FC2;
    private Integer totalArbolesParcela2FC3;
    private BigDecimal totalVolumenParcela2FC3;

    private Integer totalArbolesParcela3FC1;
    private BigDecimal totalVolumenParcela3FC1;
    private Integer totalArbolesParcela3FC2;
    private BigDecimal totalVolumenParcela3FC2;
    private Integer totalArbolesParcela3FC3;
    private BigDecimal totalVolumenParcela3FC3;

}
