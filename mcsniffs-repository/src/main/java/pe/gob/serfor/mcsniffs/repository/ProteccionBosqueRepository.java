package pe.gob.serfor.mcsniffs.repository;

import java.util.List;

import pe.gob.serfor.mcsniffs.entity.ProteccionBosqueDemarcacionEntity;
import pe.gob.serfor.mcsniffs.entity.ProteccionBosqueDetalleActividadEntity;
import pe.gob.serfor.mcsniffs.entity.ProteccionBosqueDetalleEntity;
import pe.gob.serfor.mcsniffs.entity.ProteccionBosqueEntity;
import pe.gob.serfor.mcsniffs.entity.ProteccionBosqueGestionAmbientalEntity;
import pe.gob.serfor.mcsniffs.entity.ProteccionBosqueImpactoAmbientalEntity;
import pe.gob.serfor.mcsniffs.entity.ResultClassEntity;
import pe.gob.serfor.mcsniffs.entity.Parametro.ProteccionBosqueDetalleDto;

public interface ProteccionBosqueRepository {
    ResultClassEntity ConfiguracionProteccionBosqueDemarcacion(ProteccionBosqueDemarcacionEntity param);
    ResultClassEntity RegistrarProteccionBosqueDemarcacion(List<ProteccionBosqueDemarcacionEntity> param);
    ResultClassEntity ActualizarProteccionBosqueDemarcacion(List<ProteccionBosqueDemarcacionEntity>  param);
    ResultClassEntity ObtenerProteccionBosqueDemarcacion(ProteccionBosqueDemarcacionEntity param);
    ResultClassEntity RegistrarProteccionBosqueAmbiental(List<ProteccionBosqueGestionAmbientalEntity> list);
    ResultClassEntity ListarPorFiltroProteccionBosqueAmbiental(ProteccionBosqueGestionAmbientalEntity param);
    ResultClassEntity EliminarProteccionBosqueAmbiental(ProteccionBosqueGestionAmbientalEntity param);
    ResultClassEntity RegistrarProteccionBosqueImpactoAmbiental(List<ProteccionBosqueImpactoAmbientalEntity> list);
    ResultClassEntity ListarPorFiltroProteccionBosqueImpactoAmbiental(ProteccionBosqueImpactoAmbientalEntity param);
    ResultClassEntity EliminarProteccionBosqueImpactoAmbiental(ProteccionBosqueImpactoAmbientalEntity param);

    /**
     * @autor: Rafael Azaña [15/10-2021]
     * @modificado:
     * @descripción: {CRUD DE PROTECCIÓN DEL BOSQUE}
     * @param:ProteccionBosqueEntity
     */

    ResultClassEntity RegistrarProteccionBosque(List<ProteccionBosqueEntity> list) throws Exception;
    List<ProteccionBosqueDetalleDto> listarProteccionBosque(Integer idPlanManejo, String codPlanGeneral, String subCodPlanGeneral) throws Exception;
    ResultClassEntity EliminarProteccionBosque(ProteccionBosqueDetalleDto proteccionBosqueDetalleDto) throws Exception;
    ResultClassEntity EliminarProteccionBosqueActividad(ProteccionBosqueDetalleActividadEntity param) throws Exception;
    ResultClassEntity eliminarProteccionBosqueDetalle(ProteccionBosqueDetalleEntity param) throws Exception;

    ResultClassEntity  ProteccionBosqueDetalleActividadEliminar(ProteccionBosqueDetalleActividadEntity actividad)throws Exception;


}
