package pe.gob.serfor.mcsniffs.dto.libroCTP;

import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
@Setter
@Getter
public class LibroCTPFormatoProduccionResponse {

    private Integer correlativo;
    private String produccionFecha;
    private String idTipoProducto;
    private Integer numeroProveedor;
    private String codigoPaquete;
    private String productoTipo;
    private String especieCodigo;
    private String especieComun;
    private String especieCientifico;
    private String unidadMedidaId;
    private String unidadMedida;
    private BigDecimal nuVolumen;
    private String loteNumero;
    private String observacion;

}
