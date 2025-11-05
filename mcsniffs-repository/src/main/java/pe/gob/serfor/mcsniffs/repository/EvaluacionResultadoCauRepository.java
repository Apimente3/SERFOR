package pe.gob.serfor.mcsniffs.repository;

import java.util.List;

import pe.gob.serfor.mcsniffs.entity.ResultClassEntity;
import pe.gob.serfor.mcsniffs.entity.Parametro.EvaluacionResultadoCauDto;

public interface EvaluacionResultadoCauRepository {

    List<EvaluacionResultadoCauDto> ListarEvaluacionResultadoCau(EvaluacionResultadoCauDto dto) throws Exception;
    ResultClassEntity registrarEvaluacionResultadoCau(EvaluacionResultadoCauDto p) throws Exception;

}
