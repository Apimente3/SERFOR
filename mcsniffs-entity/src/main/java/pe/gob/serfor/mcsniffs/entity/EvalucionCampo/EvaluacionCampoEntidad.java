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
public class EvaluacionCampoEntidad extends AuditoriaEntity implements Serializable {

	Integer idEvaluacionCampo;
	Integer idEvaluacionCampoEstado;
	Integer idPlanManejo;
	Boolean cites;
	Integer idInspector;
	@JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd'T'HH:mm:ss", timezone = "America/Lima")
	Date fechaInicioNotificarTitular;

}
