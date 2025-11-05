package pe.gob.serfor.mcsniffs.service;

import pe.gob.serfor.mcsniffs.entity.Dto.TituloHabilitante.TituloHabilitanteArchivoDTO;
import pe.gob.serfor.mcsniffs.entity.ResultClassEntity;

public interface TituloHabilitanteArchivoService {
    ResultClassEntity listarPorTHID(Integer idth);
    ResultClassEntity insertar(TituloHabilitanteArchivoDTO tituloHabilitanteArchivoDTO);
    ResultClassEntity actualizar(TituloHabilitanteArchivoDTO tituloHabilitanteArchivoDTO);
}
