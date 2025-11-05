package pe.gob.serfor.mcsniffs.service;

import java.util.List;

import pe.gob.serfor.mcsniffs.entity.ActividadSilviculturalDetalleEntity;
import pe.gob.serfor.mcsniffs.entity.ActividadSilviculturalEntity;
import pe.gob.serfor.mcsniffs.entity.ResultClassEntity;
import pe.gob.serfor.mcsniffs.entity.Parametro.ActividadSilviculturalDetalleDto;
import pe.gob.serfor.mcsniffs.entity.Parametro.ActividadSilviculturalDetallePgmfDto;
import pe.gob.serfor.mcsniffs.entity.Parametro.ActividadSilviculturalDto;
import pe.gob.serfor.mcsniffs.entity.PlanificacionBosque.PGMF.SistemaManejoAprovechamientoLaboresSilviculturales.SistemaManejoDto;

public interface ActividadSilviculturalService {
    ResultClassEntity<ActividadSilviculturalDto> ListarActividadSilviculturalFiltroTipo(Integer idPlanManejo,String idTipo) throws Exception;

    ResultClassEntity EliminarActividadSilviculturalPgmf(List<ActividadSilviculturalDetalleEntity> list) throws Exception;

    List<ActividadSilviculturalDetalleDto> ListarActividadSilvicultural(Integer idPlanManejo,String codigoPlan) throws Exception;
    ResultClassEntity RegistrarLaborSilvicultural(List<ActividadSilviculturalEntity> list) throws Exception;
    ResultClassEntity EliminarActividadSilviculturalDema(List<ActividadSilviculturalDetalleEntity> list) throws Exception;

    //region PFDM
    ResultClassEntity<ActividadSilviculturalDto> ListarActividadSilviculturalPFDM(Integer idPlanManejo, String idTipo) throws Exception;

    ResultClassEntity EliminarActividadSilviculturalPFDM(List<ActividadSilviculturalDetalleEntity> list) throws Exception;
    ResultClassEntity GuardarSistemaManejoPFDM(SistemaManejoDto param) throws Exception;

    //endregion

    ResultClassEntity RegistrarActividadSilvicultural(List<ActividadSilviculturalEntity> list) throws Exception;
    ResultClassEntity<List<ActividadSilviculturalDto>> ListarActividadSilviculturalCabecera(Integer idPlanManejo) throws Exception;

    ResultClassEntity listarActividadSilvicultural(ActividadSilviculturalDto dto) throws Exception;
    ResultClassEntity eliminarActividadSilvicultural(List<ActividadSilviculturalDto> dto) throws Exception;
}
