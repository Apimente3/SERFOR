package pe.gob.serfor.mcsniffs.dto.libroCTP;

import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;

@Setter
@Getter
public class LibroCTPFormatoSalidaResponse
{
    private String fechaExpedicion;
    private String tipoDocumento;
    private String numeroDocumento;
    private String productoTipo;
    private String especieComun;
    private String especieCientifico;
    private String codificacion;
    private String especieCodigo;
    private String productoCodigo;
    private String loteNumero;
    private String unidadMedida;
    private BigDecimal total;
    private String observacion;
}

