package pe.gob.serfor.mcsniffs.repository;

import java.util.List;

import pe.gob.serfor.mcsniffs.entity.TipoDocumentoEntity;

public interface TipoDocumentoRepository {
 
    List<TipoDocumentoEntity> listaTipoDocumentoFiltro(TipoDocumentoEntity dto) throws Exception;
}
