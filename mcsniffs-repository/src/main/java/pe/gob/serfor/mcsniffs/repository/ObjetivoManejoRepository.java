package pe.gob.serfor.mcsniffs.repository;


import pe.gob.serfor.mcsniffs.entity.Dto.Objetivo.ObjetivoDto;
import pe.gob.serfor.mcsniffs.entity.ObjetivoEspecificoManejoEntity;
import pe.gob.serfor.mcsniffs.entity.ObjetivoManejoEntity;
import pe.gob.serfor.mcsniffs.entity.Parametro.Dropdown;
import pe.gob.serfor.mcsniffs.entity.ParametroEntity;
import pe.gob.serfor.mcsniffs.entity.ResultClassEntity;
import pe.gob.serfor.mcsniffs.entity.ResultEntity;

import java.util.List;

public interface ObjetivoManejoRepository {
    public ResultClassEntity registrarObjetivoManejo(ObjetivoManejoEntity ObjetivoManejoEntity) throws Exception;
    public ResultClassEntity actualizarObjetivoManejo(ObjetivoManejoEntity ObjetivoManejoEntity) throws Exception;
    public ResultClassEntity obtenerObjetivoManejo(ObjetivoManejoEntity ObjetivoManejoEntity) throws Exception;
    public ResultClassEntity registrarObjetivoEspecificoManejo(List<ObjetivoEspecificoManejoEntity> ObjetivoEspecificoManejoEntityList) throws Exception;
    public ResultClassEntity actualizarObjetivoEspecificoManejo(List<ObjetivoEspecificoManejoEntity> ObjetivoEspecificoManejoEntityList) throws Exception;
    public ResultClassEntity obtenerObjetivoEspecificoManejo(ObjetivoManejoEntity ObjetivoManejoEntity) throws Exception;
    ResultClassEntity comboPorFiltroObjetivoEspecifico(ParametroEntity param) throws Exception;
    //JaquelineDB
    ResultClassEntity eliminarObjetivoManejo(ObjetivoManejoEntity param);
    ResultEntity< ObjetivoManejoEntity> listarObjetivoManejo(ObjetivoManejoEntity param);

    ResultEntity<ObjetivoDto> listarObjetivos(String codigoObjetivo, Integer idPlanManejo);

    ResultClassEntity registrarObjetivo(List<ObjetivoManejoEntity> list) throws Exception;

    ResultEntity< ObjetivoDto> listarObjetivoManejoTitular(ObjetivoManejoEntity param);

    ResultClassEntity eliminarObjetivoManejoDetalle(ObjetivoEspecificoManejoEntity param) throws Exception;
    ResultClassEntity deleteObjetivoManejoDetalle(ObjetivoEspecificoManejoEntity param) throws Exception;
}

