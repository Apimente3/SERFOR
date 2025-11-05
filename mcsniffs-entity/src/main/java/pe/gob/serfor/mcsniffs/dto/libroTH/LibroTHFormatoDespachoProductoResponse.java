package pe.gob.serfor.mcsniffs.dto.libroTH;

import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
@Setter
@Getter
public class LibroTHFormatoDespachoProductoResponse {
    private Integer item;
    private String fechaExpedicion;
    private String gtfNumero;
    private String producto;
    private String nombreComun;
    private String nombreCientifico;
    private String estado;
    private Integer cantidad;
    private String presentacion;
    private BigDecimal volumen;
    private String unidadMedida;
    private String observaciones;
    private Integer gtfRegistroId;
    private Integer idPlanManejo;

}

