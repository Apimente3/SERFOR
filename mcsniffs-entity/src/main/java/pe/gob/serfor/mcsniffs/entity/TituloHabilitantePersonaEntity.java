package pe.gob.serfor.mcsniffs.entity;

import javax.persistence.Column;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.*;
import java.sql.Date;

public class TituloHabilitantePersonaEntity {
    @Id
    @Column(name = "NU_ID_TITULOHABILITANTEPERSONA")
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer idTitulohabilitantepersona; //	int	Unchecked
    @Column(name = "NU_ID_TITULOHABILITANTE")
    private Integer idTitulohabilitante; //	int	Unchecked
    @Column(name = "TX_TIPO_PERSONA")
    private String tipoPersona; //	varchar(20)	Checked
    @Column(name = "TX_TIPO_DOCUMENTO")
    private String tipoDocumento; //	varchar(20)	Checked
    @Column(name = "TX_NUMERO_DOCUMENTO")
    private String numeroDocumento; //	varchar(50)	Checked
    @Column(name = "TX_NOMBRES")
    private String nombres; //	varchar(150)	Checked
    @Column(name = "TX_APELLIDO_PATERNO")
    private String apellidoPaterno; //	varchar(100)	Checked
    @Column(name = "TX_APELLIDO_MATERNO")
    private String apellidoMaterno; //	varchar(100)	Checked
    @Column(name = "TX_RAZON_SOCIAL")
    private String razonSocial; //	varchar(100)	Checked
    @Column(name = "TX_TIPO_RELACION")
    private String tipoRelacion; //	varchar(20)	Checked
    @Column(name = "NU_ID_PERSONA")
    private Integer idPersona; //	int	Checked
    @Column(name = "TX_DIRECCION_NOTIFICACION")
    private String direccionNotificacion; //	varchar(250)	Checked
    @Column(name = "TX_UBIGEO_NOTIFICACION")
    private String ubigeoNotificacion; //	varchar(6)	Checked
    @Column(name = "TX_EMAIL_NOTIFICACION")
    private String emailNotificacion; //	varchar(100)	Checked
    @Column(name = "TX_TELEFONO")
    private String telefono; //	varchar(20)	Checked
    @Column(name = "TX_CODIGO_REGENTE")
    private String codigoRegente; //	varchar(50)	Checked
    @Column(name = "TX_CODIGO_TIPOREGENTE")
    private String codigoTiporegente; //	varchar(10)	Checked
    @Column(name = "TX_CODIGO_CATEGORIAREGENTE")
    private String codigoCategoriaregente; //	varchar(10)	Checked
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
    private String descTipoPersona;
    @Transient
    private String descTipoDocumento;
    @Transient
    private Integer idPlanManejo;
    @Transient
    private String departamento;
    @Transient
    private String provincia;
    @Transient
    private String distrito;
    @Transient
    private String codigo;
}
