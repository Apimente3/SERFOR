package pe.gob.serfor.mcsniffs.entity;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;
import lombok.Getter;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Date;

@Data
public class CensoForestalSincroDto extends AuditoriaEntity implements Serializable {



    private Integer nuParcela;
    private Integer nuBloque;
    private Integer nuFaja;
    private String nuTipoRecurso;
    private Integer nuBosque;
    private String correlativo;
    private Integer idCodigoEspecie;
    private Integer idNombreComun;
    private Integer idNombreCientifico;
    private String descripcionOtros;
    private Integer idEspecieCodigo;
    private String codigoTipoArbol;
    private BigDecimal dap;
    private BigDecimal alturaComercial;
    private BigDecimal alturaTotal;
    private String codigoArbolCalidad;
    private BigDecimal volumen;
    private BigDecimal factorForma;
    private BigDecimal categoriaDiametrica;
    private Integer zona;
    private String nota;
    private BigDecimal cantidad;
    private String codigoUniMedida;
    private String productoTipo;
    private Integer idCensoForestal;
    private BigDecimal superficie;
    private String nombreComun;
    private String nombreCientifico;
    private String nombreNativo;
    private String nombreComercial;
    private String nombreAlterno;
    private String familia;
    private String estadoArbol;
    private String condicionArbol;
    private Integer nuCorrelativoArb;
    private String imagen;
    private String bosSec;
    private String audio;
    private Integer unidadTrabajo;
    private String codigoArbol;
    private Boolean mortandad;
    private String geometriaEste;
    private String geometriaNorte;
    private String bloqueQuinquenal;
    private String txParcelaCorte;
    private Integer idPlanManejo;
    private String txEste;
    private String txNorte;
    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd'T'HH:mm:ss.SSS'Z'", timezone = "America/Lima")
    private Date fechaTala;
    private BigDecimal volumenTala;
    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd'T'HH:mm:ss.SSS'Z'", timezone = "America/Lima")
    private Date fechaTrozado;
    private BigDecimal volumenTrozado;
    private String codigoEstadoArbol;
    private String tipoArbol;
    private BigDecimal volAcumuladoTala;
    private BigDecimal volAcumuladoTrozado;
    private Integer idSincronizacion;
    private Integer idCensoForestalDet;
    private Integer idTala;
}
