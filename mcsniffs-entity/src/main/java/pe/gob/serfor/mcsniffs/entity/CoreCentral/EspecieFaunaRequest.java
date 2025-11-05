package pe.gob.serfor.mcsniffs.entity.CoreCentral;

import lombok.Data;

@Data
public class EspecieFaunaRequest {
    Short idEspecie ;
    String nombreCientifico ;
    String nombreComun ;
    String autor ;
    String familia ;
    Integer pageNum;
    Integer pageSize;
}
