package pe.gob.serfor.mcsniffs.service;

import pe.gob.serfor.mcsniffs.entity.ParametroEntity;
import pe.gob.serfor.mcsniffs.entity.ParametroValorEntity;
import pe.gob.serfor.mcsniffs.entity.ResultClassEntity;

import java.util.List;

public interface ParametroService {

    List<ParametroValorEntity> ListarPorCodigoParametroValor(ParametroValorEntity param) throws Exception;
    ResultClassEntity registrarParametroGeneral(ParametroEntity param) throws Exception;
    ResultClassEntity actualizarParametroGeneral(ParametroEntity param) throws Exception;
    ResultClassEntity eliminarParametroGeneral(ParametroEntity param) throws Exception;
    ResultClassEntity listarTipoParametroGeneralPorFiltro(ParametroEntity param) throws Exception;

}
