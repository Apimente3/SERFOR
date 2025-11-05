package pe.gob.serfor.mcsniffs.entity.Dto.Archivo;

import lombok.Data;

@Data
public class ArchivoAprovechamientoRequest {
    private Integer idPlanManejo;
    private Integer idArchivo;
    private String codigoProceso;
    private String subCodigoProceso;
}
