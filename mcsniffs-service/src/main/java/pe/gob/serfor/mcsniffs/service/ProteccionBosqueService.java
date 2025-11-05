package pe.gob.serfor.mcsniffs.service;

import java.util.List;

import org.springframework.web.multipart.MultipartFile;

import pe.gob.serfor.mcsniffs.entity.ProteccionBosqueDemarcacionEntity;
import pe.gob.serfor.mcsniffs.entity.ProteccionBosqueDetalleActividadEntity;
import pe.gob.serfor.mcsniffs.entity.ProteccionBosqueDetalleEntity;
import pe.gob.serfor.mcsniffs.entity.ProteccionBosqueEntity;
import pe.gob.serfor.mcsniffs.entity.ProteccionBosqueGestionAmbientalEntity;
import pe.gob.serfor.mcsniffs.entity.ProteccionBosqueImpactoAmbientalEntity;
import pe.gob.serfor.mcsniffs.entity.ResultClassEntity;
import pe.gob.serfor.mcsniffs.entity.Parametro.ProteccionBosqueDetalleDto;

public interface ProteccionBosqueService {
    ResultClassEntity ConfiguracionProteccionBosqueDemarcacion(ProteccionBosqueDemarcacionEntity param) throws Exception ;
    ResultClassEntity RegistrarProteccionBosqueDemarcacion(List<ProteccionBosqueDemarcacionEntity> param) throws Exception ;
    ResultClassEntity ActualizarProteccionBosqueDemarcacion(List<ProteccionBosqueDemarcacionEntity>  param) throws Exception ;
    ResultClassEntity ObtenerProteccionBosqueDemarcacion(ProteccionBosqueDemarcacionEntity param) throws Exception ;
    ResultClassEntity RegistrarProteccionBosqueAmbiental(List<ProteccionBosqueGestionAmbientalEntity> list) throws Exception ;
    ResultClassEntity ListarPorFiltroProteccionBosqueAmbiental(ProteccionBosqueGestionAmbientalEntity param)throws Exception;
    ResultClassEntity EliminarProteccionBosqueAmbiental(ProteccionBosqueGestionAmbientalEntity param)throws Exception;
    ResultClassEntity RegistrarProteccionBosqueImpactoAmbiental(List<ProteccionBosqueImpactoAmbientalEntity> list)throws Exception;
    ResultClassEntity ListarPorFiltroProteccionBosqueImpactoAmbiental(ProteccionBosqueImpactoAmbientalEntity param)throws Exception;
    ResultClassEntity EliminarProteccionBosqueImpactoAmbiental(ProteccionBosqueImpactoAmbientalEntity param)throws Exception;

    /**
     * @autor:  Rafael Azaña [15-10-2021]
     * @descripción: {CRUD ProteccionBosque}
     * @param: ProteccionBosqueEntity
     * @return: ResponseEntity<ResponseVO>
     */

    ResultClassEntity RegistrarProteccionBosque(List<ProteccionBosqueEntity> list) throws Exception;

    ResultClassEntity  ProteccionBosqueDetalleActividadEliminar(ProteccionBosqueDetalleActividadEntity actividad) throws Exception;
    ResultClassEntity<List<ProteccionBosqueDetalleDto>> listarProteccionBosque(Integer idPlanManejo, String codPlanGeneral, String subCodPlanGeneral) throws Exception;
    ResultClassEntity EliminarProteccionBosque(ProteccionBosqueDetalleDto proteccionBosqueDetalleDto) throws Exception;

    ResultClassEntity registrarProteccionBosqueExcel(MultipartFile file, String nombreHoja, int numeroFila, int numeroColumna,
                                                        String codPlanGeneral,String subCodPlanGeneral,String codPlanGeneralDet,String subCodPlanGeneralDet,
                                                        int idPlanManejo, int idUsuarioRegistro);
    ResultClassEntity eliminarProteccionBosqueActividad(List<ProteccionBosqueDetalleActividadEntity> param) throws Exception;
    ResultClassEntity eliminarProteccionBosqueDetalle(List<ProteccionBosqueDetalleEntity> param) throws Exception;

}
