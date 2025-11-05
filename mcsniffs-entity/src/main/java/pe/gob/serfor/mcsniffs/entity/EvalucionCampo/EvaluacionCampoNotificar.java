package pe.gob.serfor.mcsniffs.entity.EvalucionCampo;

import java.io.Serializable;
import java.util.Date;

import com.fasterxml.jackson.annotation.JsonFormat;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import pe.gob.serfor.mcsniffs.entity.AuditoriaEntity;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class EvaluacionCampoNotificar extends AuditoriaEntity implements Serializable {

	Integer idEvaluacionCampoNotificar;
	Integer idEvaluacionCampo;
	String asunto;
	String entidad;
	Integer idArchivo;
	String idTipoDocumento;
	String numeroDocumento;

}
