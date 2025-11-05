package pe.gob.serfor.mcsniffs.service.aprovechamiento;

import java.util.List;

import org.springframework.core.io.ByteArrayResource;

import pe.gob.serfor.mcsniffs.entity.ResultClassEntity;
import pe.gob.serfor.mcsniffs.entity.Dto.Aprovechamiento.EvaluacionCondicionDto;

public interface EvaluacionCondicionService {

    ResultClassEntity registrar(List<EvaluacionCondicionDto> dto) throws Exception;
    ResultClassEntity listar(Integer idPlanManejo);
    ByteArrayResource generarReporteEvaluacionCondicion(Integer idPlanManejo) throws Exception;
    ByteArrayResource generarReporteEvaluacionRequisito(Integer idPlanManejo) throws Exception;
}
