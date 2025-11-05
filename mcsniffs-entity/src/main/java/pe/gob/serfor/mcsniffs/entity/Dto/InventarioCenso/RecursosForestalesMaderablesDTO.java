package pe.gob.serfor.mcsniffs.entity.Dto.InventarioCenso;

import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.util.List;

@Getter
@Setter
public class RecursosForestalesMaderablesDTO {
    private BigDecimal areaTotalCensada;
    private Integer especiesCensadas;
    private Integer arbolesCensados;
    private List<RecursosForestalesMaderablesParcelaDTO> recursosForestalesMaderablesParcelas;
}
