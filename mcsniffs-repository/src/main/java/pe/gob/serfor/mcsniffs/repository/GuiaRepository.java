package pe.gob.serfor.mcsniffs.repository;


import pe.gob.serfor.mcsniffs.dto.guia.GuiaRequest;
import pe.gob.serfor.mcsniffs.dto.guia.GuiaResponse;

import java.util.List;

public interface GuiaRepository {

    List<GuiaResponse> consultarGuias(GuiaRequest param) throws Exception;
}
