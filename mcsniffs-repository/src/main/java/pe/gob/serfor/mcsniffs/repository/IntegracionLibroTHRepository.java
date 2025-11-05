package pe.gob.serfor.mcsniffs.repository;

import pe.gob.serfor.mcsniffs.dto.integracion.LothOperacionResponse;
import pe.gob.serfor.mcsniffs.entity.ResultClassEntity;

public interface IntegracionLibroTHRepository {
    ResultClassEntity registrarLothOperacion(LothOperacionResponse param) throws Exception;
}
