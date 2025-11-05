package pe.gob.serfor.mcsniffs.repository;

import pe.gob.serfor.mcsniffs.entity.*;
import pe.gob.serfor.mcsniffs.entity.Parametro.EvaluacionAmbientalDto;

import java.util.List;

public interface EvaluacionAmbientalRepository {

        ResultClassEntity RegistrarEvaluacionAmbiental(EvaluacionAmbientalEntity evaluacionAmbientalEntity)
                        throws Exception;

        ResultClassEntity ActualizarEvaluacionAmbiental(EvaluacionAmbientalEntity evaluacionAmbientalEntity)
                        throws Exception;

        ResultClassEntity EliminarEvaluacionAmbiental(EvaluacionAmbientalEntity evaluacionAmbientalEntity)
                        throws Exception;

        ResultClassEntity ObtenerEvaluacionAmbiental(EvaluacionAmbientalEntity evaluacionAmbientalEntity)
                        throws Exception;

        ResultClassEntity registrarEvaluacionAmbientalDetalle(
                        List<EvaluacionAmbientalDetalleEntity> evaluacionAmbientalDetalleList) throws Exception;

        ResultClassEntity actualizarEvaluacionAmbientalDetalle(
                        List<EvaluacionAmbientalDetalleEntity> evaluacionAmbientalDetalleList) throws Exception;

        ResultClassEntity EliminarEvaluacionAmbientalDetalle(
                        EvaluacionAmbientalDetalleEntity evaluacionAmbientalDetalleEntity) throws Exception;

        ResultClassEntity ObtenerEvaluacionAmbientalDetalle(
                        EvaluacionAmbientalDetalleEntity evaluacionAmbientalDetalleEntity) throws Exception;

        List<EvaluacionAmbientalAprovechamientoEntity> listarEvaluacionAprovechamientoFiltro(
                        EvaluacionAmbientalAprovechamientoEntity EvaluacionAmbientalAprovechamientoEntity)
                        throws Exception;
         ResultClassEntity eliminarPlanAccionExcel(EvaluacionAmbientalAprovechamientoEntity param)
                        throws Exception;               
        ResultClassEntity registrarAprovechamientoEvaluacionAmbiental(
                        EvaluacionAmbientalAprovechamientoEntity EvaluacionAmbientalAprovechamientoEntity)
                        throws Exception;
        
        ResultClassEntity eliminarPlanVigilanciaExcel(EvaluacionAmbientalAprovechamientoEntity param)
                        throws Exception;  
        ResultClassEntity eliminarPlanContingenciaExcel(EvaluacionAmbientalAprovechamientoEntity param)
                        throws Exception;  

        List<EvaluacionAmbientalActividadEntity> listarEvaluacionActividadFiltro(
                        EvaluacionAmbientalActividadEntity evaluacionAmbientalActividadEntity) throws Exception;

        ResultClassEntity registrarActividadEvaluacionAmbiental(
                        EvaluacionAmbientalActividadEntity evaluacionAmbientalActividadEntity) throws Exception;

        ResultClassEntity registrarEvaluacionAmbientalDetalleSub(List<EvaluacionAmbientalEntity> list) throws Exception;

        ResultClassEntity registrarEvaluacionAmbientalDetalleSubXls(EvaluacionAmbientalEntity item);

        List<EvaluacionAmbientalDto> listarEvaluacionAmbiental(
                        EvaluacionAmbientalDto EvaluacionAmbientalAprovechamientoEntity) throws Exception;

        ResultClassEntity eliminarEvaluacionAmbientalAprovechamiento(EvaluacionAmbientalAprovechamientoEntity param) throws Exception;

        ResultClassEntity eliminarEvaluacionAmbientalActividad(EvaluacionAmbientalActividadEntity param) throws Exception;
        ResultClassEntity eliminarEvaluacionAmbientalAprovechamientoList(EvaluacionAmbientalAprovechamientoEntity param) throws Exception;
        ResultClassEntity eliminarEvaluacionAmbiental(EvaluacionAmbientalEntity param) throws Exception;
        ResultClassEntity eliminarListaEvaluacionAmbientalAprovechamiento(EvaluacionAmbientalAprovechamientoEntity param) throws Exception;
        ResultClassEntity eliminarListaEvaluacionAmbientalActividad(EvaluacionAmbientalActividadEntity param) throws Exception;
}
