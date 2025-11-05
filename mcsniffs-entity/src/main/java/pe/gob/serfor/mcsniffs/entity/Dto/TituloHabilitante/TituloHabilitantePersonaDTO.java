package pe.gob.serfor.mcsniffs.entity.Dto.TituloHabilitante;

import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

import java.sql.Date;

@Getter
@Setter
@ToString(callSuper = true)
public class TituloHabilitantePersonaDTO {
    private Integer idTitulohabilitantepersona; //NU_ID_TITULOHABILITANTEPERSONA	int	Unchecked
    private Integer idTitulohabilitante; //NU_ID_TITULOHABILITANTE	int	Unchecked
    private String tipoPersona; //TX_TIPO_PERSONA	varchar(20)	Checked
    private String tipoDocumento; //TX_TIPO_DOCUMENTO	varchar(20)	Checked
    private String numeroDocumento; //TX_NUMERO_DOCUMENTO	varchar(50)	Checked
    private String nombres; //TX_NOMBRES	varchar(150)	Checked
    private String apellidoPaterno; //TX_APELLIDO_PATERNO	varchar(100)	Checked
    private String apellidoMaterno; //TX_APELLIDO_MATERNO	varchar(100)	Checked
    private String razonSocial; //TX_RAZON_SOCIAL	varchar(100)	Checked
    private String tipoRelacion; //TX_TIPO_RELACION	varchar(20)	Checked
    private Integer idPersona; //NU_ID_PERSONA	int	Checked
    private String direccionNotificacion; //TX_DIRECCION_NOTIFICACION	varchar(250)	Checked
    private String ubigeoNotificacion; //TX_UBIGEO_NOTIFICACION	varchar(6)	Checked
    private String emailNotificacion; //TX_EMAIL_NOTIFICACION	varchar(100)	Checked
    private String telefono; //TX_TELEFONO	varchar(20)	Checked
    private String codigoRegente; //TX_CODIGO_REGENTE	varchar(50)	Checked
    private String codigoTiporegente; //TX_CODIGO_TIPOREGENTE	varchar(10)	Checked
    private String codigoCategoriaregente; //TX_CODIGO_CATEGORIAREGENTE	varchar(10)	Checked
    private String estado; //TX_ESTADO	char(5)	Checked
    private Integer idUsuarioRegistro; //NU_ID_USUARIO_REGISTRO	int	Checked
    private Date fechaRegistro; //FE_FECHA_REGISTRO	datetime	Checked
    private Integer idUsuarioModificacion; //NU_ID_USUARIO_MODIFICACION	int	Checked
    private Date fechaModificacion; //FE_FECHA_MODIFICACION	datetime	Checked
    private Integer idUsuarioElimina; //NU_ID_USUARIO_ELIMINA	int	Checked
    private Date fechaElimina; //FE_FECHA_ELIMINA	datetime	Checked
    private String direccion;
    private String departamento;
    private String provincia;
    private String distrito;

    private Integer idPersonaRepresentante;
    private Integer idPersonaSeguridad;
}
