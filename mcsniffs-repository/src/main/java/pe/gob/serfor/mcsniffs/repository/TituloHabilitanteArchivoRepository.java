package pe.gob.serfor.mcsniffs.repository;

import pe.gob.serfor.mcsniffs.entity.Dto.TituloHabilitante.TituloHabilitanteArchivoDTO;
import pe.gob.serfor.mcsniffs.entity.Dto.TituloHabilitante.TituloHabilitantePersonaDTO;
import pe.gob.serfor.mcsniffs.entity.ResultClassEntity;

public interface TituloHabilitanteArchivoRepository {
    ResultClassEntity listarPorTHID(Integer idth);
    ResultClassEntity insertar(TituloHabilitanteArchivoDTO tituloHabilitanteArchivoDTO);
    ResultClassEntity actualizar(TituloHabilitanteArchivoDTO tituloHabilitanteArchivoDTO);
}
