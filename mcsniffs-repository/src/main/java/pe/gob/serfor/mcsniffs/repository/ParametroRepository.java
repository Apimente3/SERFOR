package pe.gob.serfor.mcsniffs.repository;

import pe.gob.serfor.mcsniffs.entity.ParametroEntity;
import pe.gob.serfor.mcsniffs.entity.ParametroValorEntity;
import pe.gob.serfor.mcsniffs.entity.ResultClassEntity;
import pe.gob.serfor.mcsniffs.entity.SolicitudAccesoEntity;

import java.util.List;

public interface ParametroRepository {

    public List<ParametroValorEntity> ListarPorCodigoParametroValor(ParametroValorEntity param) throws Exception;
    public ResultClassEntity  listarTipoParametroGeneralPorFiltro(ParametroEntity param) throws Exception;

    public ResultClassEntity registrarParametroGeneral(ParametroEntity param) throws Exception;
    public ResultClassEntity actualizarParametroGeneral(ParametroEntity param) throws Exception;
    public ResultClassEntity eliminarParametroGeneral(ParametroEntity param) throws Exception;

}
