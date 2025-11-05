package pe.gob.serfor.mcsniffs.entity.Dto.TituloHabilitante;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

import java.math.BigDecimal;
import java.sql.Timestamp;

import java.io.Serializable;
//import java.util.Date;

@Getter
@Setter
@ToString(callSuper = true)
public class TituloHabilitanteDTO  implements Serializable {
    private Integer idTitulohabilitante; //NU_ID_TITULOHABILITANTE	int	Unchecked
    private String titulohabilitante; //TX_TITULOHABILITANTE	varchar(150)	Checked
    private String descripcion; //TX_DESCRIPCION	varchar(MAX)	Checked
    private String partidaregistral; //TX_PARTIDAREGISTRAL	varchar(25)	Checked
    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd'T'HH:mm:ss.SSS'Z'", timezone = "America/Lima")
    private Timestamp fechaInicio; //FE_FECHA_INICIO	datetime	Checked
    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd'T'HH:mm:ss.SSS'Z'", timezone = "America/Lima")
    private Timestamp fechaFin; //FE_FECHA_FIN	datetime	Checked
    private String codigoTipoth; //TX_CODIGO_TIPOTH	varchar(20)	Checked
    private String codigoEstadoth; //TX_CODIGO_ESTADOTH	varchar(20)	Checked
    private String codigoSituacion; //TX_CODIGO_SITUACION	varchar(20)	Checked
    private String codigoProcedencia; //TX_CODIGO_PROCEDENCIA	varchar(20)	Checked
    private String codigoModalidad; //TX_CODIGO_MODALIDAD	varchar(20)	Checked
    private String numeroExpediente; //TX_NUMERO_EXPEDIENTE	varchar(50)	Checked
    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd'T'HH:mm:ss.SSS'Z'", timezone = "America/Lima")
    private Timestamp fechaPresentacion; //FE_FECHA_PRESENTACION	datetime	Checked
    private BigDecimal superficietotal; //NU_SUPERFICIETOTAL	decimal(18, 4)	Checked
    private String codigoUnidadmedida; //TX_CODIGO_UNIDADMEDIDA	varchar(20)	Checked
    private String uaAsociada; //TX_UA_ASOCIADA	varchar(50)	Checked
    private Integer idUnidadofertada; //NU_ID_UNIDADOFERTADA	smallint	Checked
    private String codigoUbigeo; //TX_CODIGO_UBIGEO	varchar(6)	Checked
    private Integer remitido; //NU_REMITIDO	bit	Checked
    private String tipodocumentogestion; //TX_TIPODOCUMENTOGESTION	varchar(20)	Checked
    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd'T'HH:mm:ss.SSS'Z'", timezone = "America/Lima")
    private Timestamp fechaFirmacontrato; //FE_FECHA_FIRMACONTRATO	datetime	Checked
    private String numeroResolucion; //TX_NUMERO_RESOLUCION	varchar(100)	Checked
    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd'T'HH:mm:ss.SSS'Z'", timezone = "America/Lima")
    private Timestamp fechaResolucion; //FE_FECHA_RESOLUCION	datetime	Checked
    private Integer idAutoridadForestal; //NU_ID_AUTORIDAD_FORESTAL	int	Checked
    private Integer idAutoridadForestalDependencia; //NU_ID_AUTORIDAD_FORESTAL_DEPENDENCIA	int	Checked
    private String estado; //TX_ESTADO	char(5)	Checked
    private Integer idUsuarioRegistro; //NU_ID_USUARIO_REGISTRO	int	Checked
    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd'T'HH:mm:ss.SSS'Z'", timezone = "America/Lima")
    private Timestamp fechaRegistro; //FE_FECHA_REGISTRO	datetime	Checked
    private Integer idUsuarioModificacion; //NU_ID_USUARIO_MODIFICACION	int	Checked
    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd'T'HH:mm:ss.SSS'Z'", timezone = "America/Lima")
    private Timestamp fechaModificacion; //FE_FECHA_MODIFICACION	datetime	Checked
    private Integer idUsuarioElimina; //NU_ID_USUARIO_ELIMINA	int	Checked
    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd'T'HH:mm:ss.SSS'Z'", timezone = "America/Lima")
    private Timestamp fechaElimina; //FE_FECHA_ELIMINA	datetime	Checked

    private String deTitular;
    private String deModalidad;
    private String deEstadoth;
    private String deTipoDocumento;
    private String coTipoDocumento;
    private String numeroDocumento;

    private String departamento;
    private String provincia;
    private String distrito;


}
