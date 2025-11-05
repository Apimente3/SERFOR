package pe.gob.serfor.mcsniffs.entity;

import java.io.Serializable;

import lombok.Data;

@Data
public class ProductoTerminadoEntity extends AuditoriaEntity implements Serializable {
    private Integer idListaProductoTerminado;
    private Integer idSincronizacion;
}
