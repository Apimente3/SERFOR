package pe.gob.serfor.mcsniffs.dto.libroTH;

import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
@Setter
@Getter
public class LibroTHFormatoTrozadoResponse {

    private Integer item;
    private String fechaProcesoInicio;
    private String trozaCodigo;
    private Short ramas;
    private String nombreComun;
    private String nombreCientifico;
    private BigDecimal diametroMayor;
    private BigDecimal diametroMenor;
    private BigDecimal largo;
    private BigDecimal volumen;
    private String observaciones;
    private String estado;
    private Integer idPlanManejo;

}

