package pe.gob.serfor.mcsniffs.repository;

import java.util.List;

import pe.gob.serfor.mcsniffs.entity.ActividadSilviculturalDetalleEntity;
import pe.gob.serfor.mcsniffs.entity.ActividadSilviculturalEntity;
import pe.gob.serfor.mcsniffs.entity.ResultClassEntity;
import pe.gob.serfor.mcsniffs.entity.Parametro.ActividadSilviculturalDetalleDto;
import pe.gob.serfor.mcsniffs.entity.Parametro.ActividadSilviculturalDetallePgmfDto;
import pe.gob.serfor.mcsniffs.entity.Parametro.ActividadSilviculturalDto;

public interface ActividadSilviculturalRepository {
    ResultClassEntity<ActividadSilviculturalDto> ListarActividadSilviculturalFiltroTipo(Integer idPlanManejo,String idTipo) throws Exception;

    ResultClassEntity EliminarActividadSilviculturalPgmf(ActividadSilviculturalDetalleEntity actividadSilviculturalDetalleEntity) throws Exception;


    ResultClassEntity RegistrarLaborSilvicultural(List<ActividadSilviculturalEntity> list) throws Exception;
    ResultClassEntity EliminarActividadSilviculturalDema(ActividadSilviculturalDetalleEntity actividadSilviculturalDetalleEntity) throws Exception;
    ResultClassEntity<List<ActividadSilviculturalDto>> ListarActividadSilviculturalCabecera(Integer idPlanManejo) throws Exception;

    List<ActividadSilviculturalDetalleDto> ListarActividadSilvicultural(Integer idPlanManejo,String codigoPlan) throws Exception;


    ResultClassEntity RegistrarActividadSilvicultural(List<ActividadSilviculturalEntity> list) throws Exception;
    ResultClassEntity listarActividadSilvicultural(ActividadSilviculturalDto param) throws Exception;
    ResultClassEntity listarActividadSilviculturalDetalle(ActividadSilviculturalDto param) throws Exception;
    ResultClassEntity eliminarActividadSilvicultural(ActividadSilviculturalDto param) throws Exception;
}
