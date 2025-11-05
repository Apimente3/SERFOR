package pe.gob.serfor.mcsniffs.service;

import pe.gob.serfor.mcsniffs.dto.integracion.FiltroPlanManejo;
import pe.gob.serfor.mcsniffs.entity.ResultClassEntity;

public interface IntegracionLibroTHService {
    ResultClassEntity registrarLothOperacion(FiltroPlanManejo param, String token) throws Exception;
}
