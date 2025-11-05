package pe.gob.serfor.mcsniffs.repository.aprovechamiento;

import pe.gob.serfor.mcsniffs.entity.ResultClassEntity;
import pe.gob.serfor.mcsniffs.entity.Dto.Aprovechamiento.EvaluacionCondicionDto;

public interface EvaluacionCondicionRepository {
    ResultClassEntity registrar(EvaluacionCondicionDto dto) throws Exception;
    ResultClassEntity listar(Integer idPlanManejo);
}
