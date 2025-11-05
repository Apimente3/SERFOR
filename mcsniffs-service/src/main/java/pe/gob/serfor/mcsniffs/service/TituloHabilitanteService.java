package pe.gob.serfor.mcsniffs.service;

import pe.gob.serfor.mcsniffs.entity.Dto.TituloHabilitante.TituloHabilitanteDTO;
import pe.gob.serfor.mcsniffs.entity.*;
import pe.gob.serfor.mcsniffs.entity.Dto.InformacionTH.InformacionTHDto;

import java.util.List;

public interface TituloHabilitanteService {

    ResultClassEntity listarInformacionTH(InformacionTHDto param) throws Exception;

    ResultClassEntity buscarPorFiltrosAutoridad(Integer idDependenciaAutoridad, String modalidad, String tituloHabilitante, String tipoDocumento, String numeroDocumento, String nombres, String estado,String ubigeos,String token);
    ResultClassEntity obtenerPorId(Integer id);
    ResultClassEntity insertar(TituloHabilitanteDTO tituloHabilitanteDTO,String token);
    ResultClassEntity actualizar(TituloHabilitanteDTO tituloHabilitanteDTO,String token);
    ResultClassEntity validarVigenciaTH(Integer id);
}
