package pe.gob.serfor.mcsniffs.repository;

import pe.gob.serfor.mcsniffs.dto.integracion.GuiaResponse;
import pe.gob.serfor.mcsniffs.entity.ResultClassEntity;

public interface IntegracionGuiaRepository {
    ResultClassEntity registrarGuia(GuiaResponse param) throws Exception;
}
