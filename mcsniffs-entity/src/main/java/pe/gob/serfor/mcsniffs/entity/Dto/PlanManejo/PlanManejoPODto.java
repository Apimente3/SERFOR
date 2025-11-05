package pe.gob.serfor.mcsniffs.entity.Dto.PlanManejo;

import java.io.Serializable;
import java.util.List;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class PlanManejoPODto implements Serializable {
    private String descripcion;
    private Integer idSolicitud;
    private Integer idTipoProceso;
    private Integer idTipoPlan;
    private short idTipoEscala;
    private Integer idPlanManejoPadre;
    private String tipoClasePlan;
    private Integer idContrato;
    private Integer nroAnio;
    private String aspectoComplementario;
    private Integer nroPlanOperativo;
    private Integer idPlanManejo;
    private Integer idUsuarioRegistro;
    private List<ParcelaCortaDto> parcelas;
}
