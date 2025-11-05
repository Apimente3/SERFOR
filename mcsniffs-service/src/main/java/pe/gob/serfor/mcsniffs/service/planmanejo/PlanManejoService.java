package pe.gob.serfor.mcsniffs.service.planmanejo;

import java.util.List;

import pe.gob.serfor.mcsniffs.dto.titulohabilitante.TituloHabilitantePorPlanManejoResponse;
import pe.gob.serfor.mcsniffs.entity.ResultClassEntity;

public interface PlanManejoService {
	ResultClassEntity<TituloHabilitantePorPlanManejoResponse> encontrarTituloHabilitantes(Integer id, Boolean esPrincipal);
}
