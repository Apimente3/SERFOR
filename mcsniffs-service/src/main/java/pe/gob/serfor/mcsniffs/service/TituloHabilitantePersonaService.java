package pe.gob.serfor.mcsniffs.service;

import pe.gob.serfor.mcsniffs.entity.Dto.TituloHabilitante.TituloHabilitanteDTO;
import pe.gob.serfor.mcsniffs.entity.Dto.TituloHabilitante.TituloHabilitantePersonaDTO;
import pe.gob.serfor.mcsniffs.entity.TituloHabilitantePersonaInput;
import pe.gob.serfor.mcsniffs.entity.ResultClassEntity;

public interface TituloHabilitantePersonaService {

    ResultClassEntity listarTituloHabilitantePersona(TituloHabilitantePersonaInput dto) throws Exception;
    ResultClassEntity listarPorTHID(Integer id);
    ResultClassEntity insertar(TituloHabilitantePersonaDTO tituloHabilitantePersonaDTO,String token);
    ResultClassEntity actualizar(TituloHabilitantePersonaDTO tituloHabilitantePersonaDTO,String token);
}
