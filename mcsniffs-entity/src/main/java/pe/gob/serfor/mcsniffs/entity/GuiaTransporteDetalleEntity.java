package pe.gob.serfor.mcsniffs.entity;

import lombok.Getter;
import lombok.Setter;

import java.io.Serializable;
import java.util.List;

@Getter
@Setter
public class GuiaTransporteDetalleEntity extends AuditoriaEntity implements Serializable {

    private Integer idGuiaTransporteDet;
    private Integer idGuiaTransporte;
    private String observacion;
    private String detalle;
    private String descripcion;



}
