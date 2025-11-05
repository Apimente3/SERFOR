package pe.gob.serfor.mcsniffs.dto.libroTH;

import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
@Setter
@Getter
public class LibroTHFormatoProductoTerminadoResponse {
    private Integer item;
    private String procesoFechaIni;
    private String opNumero;
    private String productoCodigo;
    private String producto;
    private Integer idCientifico;
    private String nombreComun;
    private String nombreCientifico;
    private String estado;
    private Integer cantidad;
    private BigDecimal volumen;
    private String codigoUnidadMedida;
    private String unidadMedida;
    private String observaciones;
    private Integer idPlanManejo;
}

