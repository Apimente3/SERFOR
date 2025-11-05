package pe.gob.serfor.mcsniffs.dto.integracion;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

import java.util.Date;
import java.util.List;

@Getter
@Setter
@ToString(callSuper = true)
public class TitularResponse {
    private String numeroRuc;  //VARCHAR(20),
    private String razonSocial;
    private String tipoPersona;
    private String nuReguni; // CHAR(15) = NULL,
    private String tipoDocumento; // CHAR(1),
    private String numeroDocumento; //VARCHAR(15) ,
    private String licenciaConducirNumero; //VARCHAR(20) = NULL,
    private String nombreRep; //VARCHAR(25),
    //private String nomRazPer; //VARCHAR(120),
    private String apePatRep; //VARCHAR(25),
    private String apeMatRep; //VARCHAR(25),
    private String direcNotificacion; //VARCHAR(250),
    private String codDistRep; //VARCHAR(2),
    private String codProvRep ; //VARCHAR(2),
    private String codDptoRep; // VARCHAR(2),
    private String codRubro; // VARCHAR(2),
    private String codGiro; // VARCHAR(2),
    private String actividad; // VARCHAR(250),
    private String direccionNotificacion; // VARCHAR(250),
    private String codDist ; //VARCHAR(2),
    private String codProv; // VARCHAR(2),
    private String codDpto; // VARCHAR(2),
    private String ubigeoNotificacion; // VARCHAR(6),
    private int idAutoridadForestal; // VARCHAR(3),
    private String telefono; // VARCHAR(15),
    private String telefono2; // VARCHAR(15),
    private String fax; // VARCHAR(15) = NULL,
    private String emailNotificacion; // VARCHAR(40),
    private String web; // VARCHAR(25) = NULL,
    private String alianza; // BIT = NULL,
    private String nota; // VARCHAR(250),
    private String estado; // CHAR(1),
    private String codOfiTramite; // VARCHAR(3)=NULL,
    private String codOfiCre; // VARCHAR(3)=NULL,
    private String codOfiMod; // VARCHAR(3)=NULL,
    private int idUsuarioRegistro; // VARCHAR(9),
    @JsonFormat(pattern = "yyyy-MM-dd")
    private Date fecRegistro; // DATETIME,
    private int idUsuarioModificacion; // VARCHAR(9)=NULL,
    @JsonFormat(pattern = "yyyy-MM-dd")
    private Date fechaModificacion; // DATETIME=NULL,
    @JsonFormat(pattern = "yyyy-MM-dd")
    private Date fecRec; // DATETIME=NULL,
    @JsonFormat(pattern = "yyyy-MM-dd")
    private Date fecVal; // DATETIME=NULL,
    @JsonFormat(pattern = "yyyy-MM-dd")
    private Date dateTimestamp; // DATETIME,
    private String reniecIsValidate; // BIT = NULL,
    @JsonFormat(pattern = "yyyy-MM-dd")
    private Date reniecDateValidate; // DATETIME=NULL,
    private String sunatIsValidate; // BIT=NULL,
    @JsonFormat(pattern = "yyyy-MM-dd")
    private Date sunatDateValidate; // DATETIME=NULL,
    private String sunatValidateBy; // INT=NULL,
    private String sunatRucEstadoId; // CHAR(2) = NULL,
    private String sunatRucCondicionId; // CHAR(2) = NULL,
    private int bdOrigen; // CHAR(1),
    private String tablaOrigen; // VARCHAR(5),
    private int idTablaOrigen; // INT,
    @JsonFormat(pattern = "yyyy-MM-dd")
    private Date fecCarga; // DATETIME,
    private String idEmpresa; // INT;
    private List<TituloHabilitanteResponse> listTitulosHabilitante;
}
