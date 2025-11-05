package pe.gob.serfor.mcsniffs.entity.EvalucionCampo;

import java.io.Serializable;
import java.util.Date;
import java.util.List;

import com.fasterxml.jackson.annotation.JsonFormat;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import pe.gob.serfor.mcsniffs.entity.AuditoriaEntity;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class EvaluacionCampoEntity extends AuditoriaEntity implements Serializable {

	Integer idEvaluacionCampo;
	Integer idEvaluacionCampoEstado;
	Integer idPlanManejo;
	Boolean cites;
	Integer idInspector;
	@JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd'T'HH:mm:ss", timezone = "America/Lima")
	Date fechaInicioNotificarTitular;
	@JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd'T'HH:mm:ss", timezone = "America/Lima")
	Date fechaFinNotificarTitular;
	@JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd'T'HH:mm:ss", timezone = "America/Lima")
	Date fechaDocumentoNotificarTitular;
	String numeroDocumentoNotificarTitular;
	String asuntoNotificarTitular;
	Boolean check;
	String motivoSuspension;
	@JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd'T'HH:mm:ss", timezone = "America/Lima")
	Date fechaInicioSuspension;
	@JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd'T'HH:mm:ss", timezone = "America/Lima")
	Date fechaFinSuspension;
	@JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd'T'HH:mm:ss", timezone = "America/Lima")
	Date fechaDocumentoSuspension;
	String numeroDocumentoSuspension;
	String asuntoSuspension;
	@JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd'T'HH:mm:ss", timezone = "America/Lima")
	Date fechaNotificacionSuspension;
	@JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd'T'HH:mm:ss", timezone = "America/Lima")
	Date fechaInicioImpedimentos;
	@JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd'T'HH:mm:ss", timezone = "America/Lima")
	Date fechaFinImpedimentos;
	Boolean comunidadNatidadCampesina;
	Boolean resultadoFavorable;
	Integer idEvaluacionCampoVersion;
	String evaluacionCampoEstado;
	String titular;
	String apellidoTitular;
	String numThActoAdmin;
	Integer documentoGestion;
	String tipoDocumentoGestion;
	String tipoDocumentoGestionTexto;
	String email;
	String comentario;
	
	Integer idArchivo;
	@JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd'T'HH:mm:ss", timezone = "America/Lima")
	Date fechaDocumento;
	String tipoDocumento;
	String numeroDocumento;
	String asunto;
	 List<EvaluacionCampoEntidad> listaEvaluacionCampoEntidad;
	 List<EvaluacionCampoNotificar> listNotificar;

	 //resultado
	 String tipoDocumentoResultado;
	 String numeroDocumentoResultado;
	@JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd'T'HH:mm:ss", timezone = "America/Lima")
	 Date fechaDocumentoResultado;
	 @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd'T'HH:mm:ss", timezone = "America/Lima")
	 Integer idArchivoResultado;
	@JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd'T'HH:mm:ss", timezone = "America/Lima")
	Date fechaNotificacionTitular;
     Boolean notificacion;
	 Boolean notificacionSuspension;
	@JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd'T'HH:mm:ss", timezone = "America/Lima")
	Date feFechaDocumentoInfo;
	String asuntoInfo;
	String codigoPerfil;
	String descripcionPerfil;
	String codigoAplicacion;
	String ubigeos;
	String inspector;
	String tipoInspeccion;
	String descripcionPlan;
	String codigoEstado;
}
