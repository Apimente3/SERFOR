package pe.gob.serfor.mcsniffs.repository;

import pe.gob.serfor.mcsniffs.entity.ProcesoOfertaDto;
import pe.gob.serfor.mcsniffs.entity.ProcesoOfertaDtoInput;
import pe.gob.serfor.mcsniffs.entity.ProcesoOfertaEntity;
import pe.gob.serfor.mcsniffs.entity.ProcesoOfertaRequestEntity;
import pe.gob.serfor.mcsniffs.entity.ProcesoOfertaSecuenciaDtoInput;
import pe.gob.serfor.mcsniffs.entity.ResultClassEntity;

public interface ProcesoOfertaRepository {
    ResultClassEntity guardarProcesoOferta(ProcesoOfertaEntity obj) throws Exception;
    ResultClassEntity listarProcesoOferta(ProcesoOfertaRequestEntity obj);
    ResultClassEntity actualizarEsttatusProcesoOferta(Integer IdProcesoOferta, Integer IdStatus, Integer IdUsuarioModificacion);
    ResultClassEntity eliminarProcesoOferta(ProcesoOfertaRequestEntity obj)throws Exception;

    ResultClassEntity listaProcesoOferta(ProcesoOfertaDtoInput obj);
    ResultClassEntity secuenciaProcesoOferta(ProcesoOfertaDtoInput obj);
    ResultClassEntity eliminarProcessOferta(ProcesoOfertaDtoInput obj);
    ResultClassEntity registrarProcesoOferta(ProcesoOfertaDto dto) throws Exception;
    ResultClassEntity actualizarEstadoProcesoOferta(ProcesoOfertaDto dto);

    ResultClassEntity registrarProcesoOfertaTituloHabilitante(ProcesoOfertaDto dto) throws Exception;
    ResultClassEntity actualizarEstadoProcesoOfertaTituloHabilitante(ProcesoOfertaDto dto);
    
}
