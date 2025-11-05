package pe.gob.serfor.mcsniffs.repository;

import pe.gob.serfor.mcsniffs.entity.Dto.TituloHabilitante.TituloHabilitanteDTO;
import pe.gob.serfor.mcsniffs.entity.Dto.TituloHabilitante.TituloHabilitantePersonaDTO;
import pe.gob.serfor.mcsniffs.entity.TituloHabilitantePersona;
import pe.gob.serfor.mcsniffs.entity.TituloHabilitantePersonaInput;
import pe.gob.serfor.mcsniffs.entity.ResultClassEntity;

public interface TituloHabilitantePersonaRepository {

    ResultClassEntity  listarTituloHabilitantePersona(TituloHabilitantePersonaInput obj);

    ResultClassEntity listarPorTHID(Integer idth);
    ResultClassEntity insertar(TituloHabilitantePersonaDTO tituloHabilitantePersonaDTO);
    ResultClassEntity actualizar(TituloHabilitantePersonaDTO tituloHabilitantePersonaDTO);

}
