package pe.gob.serfor.mcsniffs.entity.CoreCentral;

import java.io.Serializable;

import lombok.Data;

@Data
public class UbigeoDto implements Serializable {
    private int idDistrito;
    private String ubigeo;
    private String nombreDistrito;
    private int idProvincia;
    private String nombreProvincia;
    private int idDepartamento;
    private String nombreDepartamento;

}
