package pe.gob.serfor.mcsniffs.dto.libroTH;

import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
@Setter
@Getter
public class LibroTHFormatoConsumoTrozasResponse {
    private Integer item;
    private String fecha;
    private String trozaCodigo;
    private String nombreComun;
    private String nombreCientifico;
    private BigDecimal diametroMayor;
    private BigDecimal diametroMenor;
    private BigDecimal largo;
    private BigDecimal volumen;
    private String observaciones;
    private Integer idPlanManejo;

}

