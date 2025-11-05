package pe.gob.serfor.mcsniffs.service;

import pe.gob.serfor.mcsniffs.entity.ProcesoOfertaDto;
import pe.gob.serfor.mcsniffs.entity.ProcesoOfertaDtoInput;
import pe.gob.serfor.mcsniffs.entity.ProcesoOfertaEntity;
import pe.gob.serfor.mcsniffs.entity.ProcesoOfertaRequestEntity;
import pe.gob.serfor.mcsniffs.entity.ProcesoOfertaSecuenciaDtoInput;
import pe.gob.serfor.mcsniffs.entity.ResultClassEntity;

public interface ProcesoOfertaService {
    ResultClassEntity guardarProcesoOferta(ProcesoOfertaEntity obj) throws Exception;
    ResultClassEntity listarProcesoOferta(ProcesoOfertaRequestEntity obj);
    ResultClassEntity actualizarEsttatusProcesoOferta(Integer IdProcesoOferta, Integer IdStatus, Integer IdUsuarioModificacion);
    ResultClassEntity eliminarProcesoOferta(ProcesoOfertaRequestEntity obj)throws Exception;

    ResultClassEntity listaProcesoOferta(ProcesoOfertaDtoInput obj);
    ResultClassEntity secuenciaProcesoOferta(ProcesoOfertaDtoInput obj);
    ResultClassEntity registrarProcesoOferta(ProcesoOfertaDto dto) throws Exception; 
    ResultClassEntity eliminarProcessOferta(ProcesoOfertaDtoInput obj);

    ResultClassEntity actualizarEstadoProcesoOferta(ProcesoOfertaDto obj);

    
    ResultClassEntity registrarProcesoOfertaTituloHabilitante(ProcesoOfertaDto dto) throws Exception; 
    ResultClassEntity actualizarEstadoProcesoOfertaTituloHabilitante(ProcesoOfertaDto obj);
    

}
