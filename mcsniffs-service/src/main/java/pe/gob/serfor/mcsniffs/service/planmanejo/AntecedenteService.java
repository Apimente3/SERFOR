package pe.gob.serfor.mcsniffs.service.planmanejo;

import java.util.List;

import pe.gob.serfor.mcsniffs.dto.planmanejo.AntecedenteRequest;
import pe.gob.serfor.mcsniffs.dto.planmanejo.AntecedenteResponse;
import pe.gob.serfor.mcsniffs.dto.planmanejo.EliminarRequest;
import pe.gob.serfor.mcsniffs.entity.ResultClassEntity;

public interface AntecedenteService {
	ResultClassEntity<?> guardar(List<AntecedenteRequest> dto);
	ResultClassEntity<?> eliminar(EliminarRequest dto);
	ResultClassEntity<AntecedenteResponse> encontrarPor(Integer idPlanManejo, String codigo);
}
