package pe.gob.serfor.mcsniffs.entity;

import lombok.Getter;
import lombok.Setter;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;

@Getter
@Setter
public class ListaProductoTerminadoEntity extends AuditoriaEntity implements Serializable {
    private	Integer idListaProductoTerminado;
    private	Integer idListaProductoTerminadoDesktop;
    private Integer idGuiaTransporteForestal;
    private Integer idSincronizacion;
    private String CodigoNumListProdTerminado;
}
