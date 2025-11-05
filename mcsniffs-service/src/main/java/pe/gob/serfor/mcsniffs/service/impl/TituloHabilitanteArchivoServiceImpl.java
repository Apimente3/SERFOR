package pe.gob.serfor.mcsniffs.service.impl;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import pe.gob.serfor.mcsniffs.entity.Dto.TituloHabilitante.TituloHabilitanteArchivoDTO;
import pe.gob.serfor.mcsniffs.entity.ResultClassEntity;
import pe.gob.serfor.mcsniffs.repository.TituloHabilitanteArchivoRepository;
import pe.gob.serfor.mcsniffs.repository.TituloHabilitantePersonaRepository;
import pe.gob.serfor.mcsniffs.service.TituloHabilitanteArchivoService;
import pe.gob.serfor.mcsniffs.service.TituloHabilitantePersonaService;

@Service
public class TituloHabilitanteArchivoServiceImpl implements TituloHabilitanteArchivoService {

    @Autowired
    TituloHabilitanteArchivoRepository tituloHabilitanteArchivoRepository;
    @Override
    public ResultClassEntity listarPorTHID(Integer idth) {
        return tituloHabilitanteArchivoRepository.listarPorTHID(idth);
    }

    @Override
    public ResultClassEntity insertar(TituloHabilitanteArchivoDTO tituloHabilitanteArchivoDTO) {
        return tituloHabilitanteArchivoRepository.insertar(tituloHabilitanteArchivoDTO);
    }

    @Override
    public ResultClassEntity actualizar(TituloHabilitanteArchivoDTO tituloHabilitanteArchivoDTO) {
        return tituloHabilitanteArchivoRepository.actualizar(tituloHabilitanteArchivoDTO);
    }
}
