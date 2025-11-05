package pe.gob.serfor.mcsniffs.dto.libroCTP;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.sql.Date;
import java.sql.Timestamp;

@Getter
@Setter
public class LibroCTPFormatoIngresoResponse {

    private Timestamp fecha;
    private Integer idLopIngreso;
    private Integer idEstablecimiento;
    private Integer idGuia;
    private String registroNumero;
    private Integer idGuiaDetalle;
    private String fechaRecepcion;
    private String tipoDocumento;
    private String numDocumento;
    private Integer numeroProveedor;
    private String productoTipo;
    private String especieComun;
    private String especieCientifico;
    private String codigoTroza;
    private String codigoPlanta;
    private String uMedida;
    private Integer nuCantidad;
    private String observacion;
    private String observacionIngresoDetalle;
    private BigDecimal nuVolumen;
    private String estadoIngreso;
    private Integer idUsuarioRegistro;
    private Integer idParentIngreso;
    private BigDecimal diametroMenor;
    private BigDecimal diametroMayor;
    private BigDecimal largo;
    private Timestamp fechaConsumo;
    private Integer idUsuarioComun;
    private Integer idUsuarioRetrozado;
    private Timestamp fechaRetrozado;
    private String codigoPadre;
}


