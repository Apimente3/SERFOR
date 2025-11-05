package pe.gob.serfor.mcsniffs.dto.libroCTP;

import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;

@Getter
@Setter
public class LibroCTPFormatoConsumoResponse {

    private String fechaConsumo;
    private String productoTipo;
    private String especieComun;
    private String especieCientifico;
    private String codigoPlanta;
    private Integer numeroProveedor;
    private String unidadMedida;
    private BigDecimal nuCantidad;
    private BigDecimal nuVolumen;
    private String loteNumero;
    private String observaciones;

}
