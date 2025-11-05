package pe.gob.serfor.mcsniffs.entity.Dto.Aprovechamiento;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
@Data
@Getter
@Setter
@NoArgsConstructor
public class ContratoReformulacionResponse {

    private Integer idPlanManejo;
    private Integer idContrato;
    private String tituloHabilitante;
    private boolean vigencia;
    private String descripcionPlanManejoTipoPlan;
   
}
