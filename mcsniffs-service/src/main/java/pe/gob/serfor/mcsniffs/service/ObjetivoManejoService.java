package pe.gob.serfor.mcsniffs.service;

import pe.gob.serfor.mcsniffs.entity.Dto.Objetivo.ObjetivoDto;
import pe.gob.serfor.mcsniffs.entity.ObjetivoEspecificoManejoEntity;
import pe.gob.serfor.mcsniffs.entity.ObjetivoManejoEntity;
import pe.gob.serfor.mcsniffs.entity.Parametro.Dropdown;
import pe.gob.serfor.mcsniffs.entity.ParametroEntity;
import pe.gob.serfor.mcsniffs.entity.ResultClassEntity;
import pe.gob.serfor.mcsniffs.entity.ResultEntity;

import java.util.List;

public interface ObjetivoManejoService {
     ResultClassEntity registrarObjetivoManejo(ObjetivoManejoEntity ObjetivoManejoEntity) throws Exception;
     ResultClassEntity actualizarObjetivoManejo(ObjetivoManejoEntity ObjetivoManejoEntity) throws Exception;
     ResultClassEntity obtenerObjetivoManejo(ObjetivoManejoEntity ObjetivoManejoEntity) throws Exception;

     ResultClassEntity registrarObjetivoEspecificoManejo(List<ObjetivoEspecificoManejoEntity> ObjetivoEspecificoManejoEntityList) throws Exception;
     ResultClassEntity actualizarObjetivoEspecificoManejo(List<ObjetivoEspecificoManejoEntity> ObjetivoEspecificoManejoEntityList) throws Exception;
     ResultClassEntity obtenerObjetivoEspecificoManejo(ObjetivoManejoEntity ObjetivoManejoEntity) throws Exception;
     ResultClassEntity comboPorFiltroObjetivoEspecifico(ParametroEntity param) throws Exception;
//Jaqueline DB
     ResultClassEntity eliminarObjetivoManejo(ObjetivoManejoEntity param);
     ResultEntity<ObjetivoManejoEntity> listarObjetivoManejo(ObjetivoManejoEntity param);
     ResultEntity<ObjetivoDto> listarObjetivos(String codigoObjetivo, Integer idPlanManejo);
     ResultClassEntity registrarObjetivo(List<ObjetivoManejoEntity> list) throws Exception;
     //Jason Retamozo
     ResultEntity<ObjetivoDto> listarObjetivoManejoTitular(ObjetivoManejoEntity param);
     
     ResultClassEntity eliminarObjetivoManejoDetalle(ObjetivoEspecificoManejoEntity param) throws Exception;
     ResultClassEntity deleteObjetivoManejoDetalle(ObjetivoEspecificoManejoEntity param) throws Exception;

     
}
