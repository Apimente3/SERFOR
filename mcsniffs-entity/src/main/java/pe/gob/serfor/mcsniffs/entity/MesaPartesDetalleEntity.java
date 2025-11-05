package pe.gob.serfor.mcsniffs.entity;

import lombok.Getter;
import lombok.Setter;

import java.io.Serializable;

@Getter
@Setter
public class MesaPartesDetalleEntity extends AuditoriaEntity implements Serializable {

    private Integer idMesaPartesDetalle;
    private Integer idMesaPartes;
    private String codigoTipo;
    private String conforme;
    private String observacion;
    private String descripcion;
    private Integer idArchivo;

}
