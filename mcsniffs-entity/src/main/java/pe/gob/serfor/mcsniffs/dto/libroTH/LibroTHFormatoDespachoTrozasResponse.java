package pe.gob.serfor.mcsniffs.dto.libroTH;

import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
@Setter
@Getter
public class LibroTHFormatoDespachoTrozasResponse {

    private Integer item;
    private String gtfFecha;
    private String listaNumero;
    private String listaFecha;
    private String nombreComun;
    private String nombreCientifico;
    private String idTroza;
    private String codigoDespacho;
    private String gtfNumero;
    private Integer gtfRegistroId;
    private String observaciones;
    private Integer idPlanManejo;
}

