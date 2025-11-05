package pe.gob.serfor.mcsniffs.service;

import pe.gob.serfor.mcsniffs.dto.guia.GuiaRequest;
import pe.gob.serfor.mcsniffs.entity.ResultClassEntity;

public interface GuiaService {

    ResultClassEntity consultarGuias(GuiaRequest guiaRequest) throws Exception;
}
