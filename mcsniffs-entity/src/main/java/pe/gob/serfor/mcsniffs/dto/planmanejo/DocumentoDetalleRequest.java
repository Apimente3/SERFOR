package pe.gob.serfor.mcsniffs.dto.planmanejo;

import lombok.Data;

@Data
public class DocumentoDetalleRequest {
    Integer id;
    String codigo;
    String descripcion;
    Integer idArchivo;
    String codigoTipoPlan;
}
