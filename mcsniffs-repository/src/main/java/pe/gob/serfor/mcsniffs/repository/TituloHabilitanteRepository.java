package pe.gob.serfor.mcsniffs.repository;

import pe.gob.serfor.mcsniffs.entity.*;
import pe.gob.serfor.mcsniffs.entity.Dto.InformacionTH.InformacionTHDto;
import pe.gob.serfor.mcsniffs.entity.Dto.TituloHabilitante.TituloHabilitanteDTO;

import java.util.List;

public interface TituloHabilitanteRepository {

    ResultClassEntity listarInformacionTH(InformacionTHDto param) throws Exception;

    ResultClassEntity buscarPorFiltrosAutoridad(Integer idDependenciaAutoridad, String modalidad, String tituloHabilitante, String tipoDocumento, String numeroDocumento, String nombres, String estado,String ubigeos);
    ResultClassEntity obtenerPorId(Integer id);
    ResultClassEntity insertar(TituloHabilitanteDTO tituloHabilitanteDTO);
    ResultClassEntity actualizar(TituloHabilitanteDTO tituloHabilitanteDTO);
    ResultClassEntity validarVigenciaTH(Integer id);
}
