package pe.gob.serfor.mcsniffs.entity;

import java.io.Serializable;
import java.util.Date;

import lombok.Data;
@Data
public class OrdenProduccionEntity extends AuditoriaEntity implements Serializable {
    
    private Integer idOrdenProduccion;
    private Integer idOrdenDesktop;
    private Date fechaConsumo ;
    private Integer idResolucion;
    private String estado;
    private Date fechaSincronizacion;
    private Integer idSincronizacion;
    private String nombreCientifico;
    private String nombreComun;
    private Integer productoTroza;
    private String titular;
    private String resolucion;
    private Integer idPlanManejo;
    private String observacion;
    private Integer idListaProductoTerminado;
    private Integer cantidadProducto;
    private Integer idOrdenProductoTerminado;
    private String codigoListaProductoTerminado;


}
