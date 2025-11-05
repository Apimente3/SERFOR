package pe.gob.serfor.mcsniffs.entity.Dto.TituloHabilitante;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

import java.sql.Date;
import java.sql.Timestamp;

@Getter
@Setter
@ToString(callSuper = true)
public class TituloHabilitanteArchivoDTO {
    private Integer idTitulohabilitanteArchivo; //NU_ID_TITULOHABILITANTE_ARCHIVO	int	Unchecked
    private Integer idTitulohabilitante; //NU_ID_TITULOHABILITANTE	int	Unchecked
    private Integer idArchivo; //NU_ID_ARCHIVO	int	Unchecked
    private String codigoTipoarchivo; //TX_CODIGO_TIPOARCHIVO	varchar(20)	Checked
    private String codigoTipodocumento; //TX_CODIGO_TIPODOCUMENTO	varchar(20)	Checked
    private String numeroDocumento; //TX_NUMERO_DOCUMENTO	varchar(100)	Checked
    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd", timezone = "America/Lima")
    private Timestamp fechaDocumento; //FE_FECHA_DOCUMENTO	datetime	Checked
    private String asunto; //TX_ASUNTO	varchar(500)	Unchecked
    private String estado; //TX_ESTADO	char(5)	Checked
    private Integer idUsuarioRegistro; //NU_ID_USUARIO_REGISTRO	int	Checked
    private Timestamp fechaRegistro; //FE_FECHA_REGISTRO	datetime	Checked
    private Integer idUsuarioModificacion; //NU_ID_USUARIO_MODIFICACION	int	Checked
    private Timestamp fechaModificacion; //FE_FECHA_MODIFICACION	datetime	Checked
    private Integer idUsuarioElimina; //NU_ID_USUARIO_ELIMINA	int	Checked
    private Timestamp fechaElimina; //FE_FECHA_ELIMINA	datetime	Checked
    private String deTipodocumento;
}
