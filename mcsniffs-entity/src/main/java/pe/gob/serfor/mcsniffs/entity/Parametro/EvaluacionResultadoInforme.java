package pe.gob.serfor.mcsniffs.entity.Parametro;

import java.io.Serializable;

import lombok.Data;
import lombok.Getter;
import lombok.Setter;
import pe.gob.serfor.mcsniffs.entity.AuditoriaEntity;


@Data
@Getter
@Setter
public class EvaluacionResultadoInforme extends AuditoriaEntity implements Serializable {
     
    private String lugar;
    private String nombre;
    private String nroResolucion;
    private String nroInformeTecnico;
    private String fechaResolucion;

}
