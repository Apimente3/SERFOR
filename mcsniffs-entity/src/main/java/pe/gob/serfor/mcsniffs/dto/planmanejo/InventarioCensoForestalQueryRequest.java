package pe.gob.serfor.mcsniffs.dto.planmanejo;

import lombok.Data;

@Data
public class InventarioCensoForestalQueryRequest {
	Integer idPlanManejo;
	String unidadMedida;
	String tipoPlan;
	String tipoRecurso;
	String tipo;
}
