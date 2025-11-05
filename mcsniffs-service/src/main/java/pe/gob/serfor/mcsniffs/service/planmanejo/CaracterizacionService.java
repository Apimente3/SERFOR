package pe.gob.serfor.mcsniffs.service.planmanejo;

import java.util.List;

import pe.gob.serfor.mcsniffs.dto.planmanejo.CaracterizacionRequest;
import pe.gob.serfor.mcsniffs.dto.planmanejo.CaracterizacionResponse;
import pe.gob.serfor.mcsniffs.dto.planmanejo.EliminarRequest;
import pe.gob.serfor.mcsniffs.entity.ResultClassEntity;

public interface CaracterizacionService {
	ResultClassEntity<?> guardar(List<CaracterizacionRequest> dto);
	ResultClassEntity<?> eliminar(EliminarRequest dto);
	ResultClassEntity<CaracterizacionResponse> encontrarPor(Integer idPlanManejo, String codigo);
}
