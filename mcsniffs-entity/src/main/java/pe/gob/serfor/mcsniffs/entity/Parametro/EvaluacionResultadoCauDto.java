package pe.gob.serfor.mcsniffs.entity.Parametro;

import java.io.Serializable;

import lombok.Data;
import lombok.Getter;
import lombok.Setter;
import pe.gob.serfor.mcsniffs.entity.AuditoriaEntity;

@Data
@Getter
@Setter
public class EvaluacionResultadoCauDto extends AuditoriaEntity implements Serializable {

    private Integer idEvaluacionResultadoCau;
    private Integer idEvaluacionResultado;
    private String codigo;
    private Boolean check;
    private String codigoDescripcion;
    
}
