package pe.gob.serfor.mcsniffs.entity;

import java.io.Serializable;

import lombok.Data;

@Data
public class ProcesoPostulacionResquestEntity implements Serializable {
    private Integer IdProcesoPostulacion;
    private ProcesoPostulacionEntity procesopostulacion;
    private Integer IdUsuarioPostulacion;
    private Anexo1Entity anexo1;
    private Anexo2Entity anexo2;
    private Anexo3Entity anexo3;

    private Integer idUnidadOfertable;
    private String estadoProceso;
    private Integer indice;
    private Integer limite;
}
