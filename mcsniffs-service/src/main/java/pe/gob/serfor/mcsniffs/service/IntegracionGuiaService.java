package pe.gob.serfor.mcsniffs.service;

import pe.gob.serfor.mcsniffs.dto.integracion.FiltroGuias;
import pe.gob.serfor.mcsniffs.entity.ResultClassEntity;

public interface IntegracionGuiaService {
    ResultClassEntity registrarGuia(FiltroGuias param, String token) throws Exception;
}
