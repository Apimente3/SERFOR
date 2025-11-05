package pe.gob.serfor.mcsniffs.entity;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Getter;
import lombok.Setter;

import java.io.Serializable;
import java.math.BigDecimal;
import java.sql.Date;
import javax.persistence.*;

@Getter
@Setter
@Entity
@Table(schema = "TituloHabilitante", name = "T_MVC_TITULOHABILITANTE")
public class TituloHabilitanteEntity /*extends AuditoriaEntity*/ implements Serializable {
    @Id
    @Column(name = "NU_ID_TITULOHABILITANTE")
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer idTituloHabilitante; //	int	Unchecked
    @Column(name = "TX_TITULOHABILITANTE")
    private String titulohabilitante; //	varchar(150)	Checked
    @Column(name = "TX_DESCRIPCION")
    private String descripcion; //	varchar(MAX)	Checked
    @Column(name = "TX_PARTIDAREGISTRAL")
    private String partidaregistral; //	varchar(25)	Checked
    @Column(name = "FE_FECHA_INICIO")
    private Date fechaInicio; //	datetime	Checked
    @Column(name = "FE_FECHA_FIN")
    private Date fechaFin; //	datetime	Checked
    @Column(name = "TX_CODIGO_TIPOTH")
    private String codigoTipoth; //	varchar(20)	Checked
    @Column(name = "TX_CODIGO_ESTADOTH")
    private String codigoEstadoth; //	varchar(20)	Checked
    @Column(name = "TX_CODIGO_SITUACION")
    private String codigoSituacion; //	varchar(20)	Checked
    @Column(name = "TX_CODIGO_PROCEDENCIA")
    private String codigoProcedencia; //	varchar(20)	Checked
    @Column(name = "TX_CODIGO_MODALIDAD")
    private String codigoModalidad; //	varchar(20)	Checked
    @Column(name = "TX_NUMERO_EXPEDIENTE")
    private String numeroExpediente; //	varchar(50)	Checked
    @Column(name = "FE_FECHA_PRESENTACION")
    private Date fechaPresentacion; //	datetime	Checked
    @Column(name = "NU_SUPERFICIETOTAL")
    private BigDecimal superficietotal; //	decimal(18, 4)	Checked
    @Column(name = "TX_CODIGO_UNIDADMEDIDA")
    private String codigoUnidadmedida; //	varchar(20)	Checked
    @Column(name = "TX_UA_ASOCIADA")
    private String uaAsociada; //	varchar(50)	Checked
    @Column(name = "NU_ID_UNIDADOFERTADA")
    private Integer idUnidadofertada; //	smallint	Checked
    @Column(name = "TX_CODIGO_UBIGEO")
    private String codigoUbigeo; //	varchar(6)	Checked
    @Column(name = "NU_REMITIDO")
    private Integer remitido; //	bit	Checked
    @Column(name = "TX_TIPODOCUMENTOGESTION")
    private String tipodocumentogestion; //	varchar(20)	Checked
    @Column(name = "FE_FECHA_FIRMACONTRATO")
    private Date fechaFirmacontrato; //	datetime	Checked
    @Column(name = "TX_NUMERO_RESOLUCION")
    private String numeroResolucion; //	varchar(100)	Checked
    @Column(name = "FE_FECHA_RESOLUCION")
    private Date fechaResolucion; //	datetime	Checked
    @Column(name = "NU_ID_AUTORIDAD_FORESTAL")
    private Integer idAutoridadForestal; //	int	Checked
    @Column(name = "NU_ID_AUTORIDAD_FORESTAL_DEPENDENCIA")
    private Integer idAutoridadForestalDependencia; //	int	Checked
    @Column(name = "TX_ESTADO")
    private String estado; //	char(5)	Checked
    @Column(name = "NU_ID_USUARIO_REGISTRO")
    private Integer idUsuarioRegistro; //	int	Checked
    @Column(name = "FE_FECHA_REGISTRO")
    private Date fechaRegistro; //	datetime	Checked
    @Column(name = "NU_ID_USUARIO_MODIFICACION")
    private Integer idUsuarioModificacion; //	int	Checked
    @Column(name = "FE_FECHA_MODIFICACION")
    private Date fechaModificacion; //	datetime	Checked
    @Column(name = "NU_ID_USUARIO_ELIMINA")
    private Integer idUsuarioElimina; //	int	Checked
    @Column(name = "FE_FECHA_ELIMINA")
    private Date fechaElimina; //	datetime	Checked

    @Transient
    private String codigoUnico;
    @Transient
    private String codigoResumido;
    @Transient
    private String procedencia;
    @Transient
    private String estadoTH;
    @Transient
    private String modalidad;
    @Transient
    private Integer idPermisoForestal;
}
