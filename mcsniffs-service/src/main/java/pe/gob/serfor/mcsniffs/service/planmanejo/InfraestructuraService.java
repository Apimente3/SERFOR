package pe.gob.serfor.mcsniffs.service.planmanejo;

import pe.gob.serfor.mcsniffs.dto.planmanejo.InfraestructuraRequest;
import pe.gob.serfor.mcsniffs.dto.planmanejo.InfraestructuraResponse;

import java.util.List;

import pe.gob.serfor.mcsniffs.dto.planmanejo.EliminarRequest;
import pe.gob.serfor.mcsniffs.entity.ResultClassEntity;

public interface InfraestructuraService {
	ResultClassEntity<?> guardar(List<InfraestructuraRequest> dto);
	ResultClassEntity<?> eliminar(EliminarRequest dto);
	ResultClassEntity<InfraestructuraResponse> encontrarPor(Integer idPlanManejo, String codigo);
}
