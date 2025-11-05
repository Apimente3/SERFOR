package pe.gob.serfor.mcsniffs.service;

import org.springframework.web.multipart.MultipartFile;
import pe.gob.serfor.mcsniffs.entity.*;
import pe.gob.serfor.mcsniffs.entity.Parametro.EvaluacionAmbientalDto;

import java.util.List;

public interface EvaluacionAmbientalService {
        ResultClassEntity RegistrarEvaluacionAmbiental(EvaluacionAmbientalEntity evaluacionAmbientalEntity)
                        throws Exception;

        ResultClassEntity ActualizarEvaluacionAmbiental(EvaluacionAmbientalEntity evaluacionAmbientalEntity)
                        throws Exception;

        ResultClassEntity EliminarEvaluacionAmbiental(EvaluacionAmbientalEntity evaluacionAmbientalEntity)
                        throws Exception;

        ResultClassEntity ObtenerEvaluacionAmbiental(EvaluacionAmbientalEntity evaluacionAmbientalEntity)
                        throws Exception;

        ResultClassEntity RegistrarEvaluacionAmbientalDetalle(
                        List<EvaluacionAmbientalDetalleEntity> evaluacionAmbientalDetalleList) throws Exception;

        ResultClassEntity ActualizarEvaluacionAmbientalDetalle(
                        List<EvaluacionAmbientalDetalleEntity> evaluacionAmbientalDetalleList) throws Exception;

        ResultClassEntity EliminarEvaluacionAmbientalDetalle(
                        EvaluacionAmbientalDetalleEntity evaluacionAmbientalDetalleEntity) throws Exception;

        ResultClassEntity ObtenerEvaluacionAmbientalDetalle(
                        EvaluacionAmbientalDetalleEntity evaluacionAmbientalDetalleEntity) throws Exception;

        List<EvaluacionAmbientalAprovechamientoEntity> listarEvaluacionAprovechamientoFiltro(
                        EvaluacionAmbientalAprovechamientoEntity evaluacionAmbientalAprovechamientoEntity)
                        throws Exception;

        ResultClassEntity registrarAprovechamientoEvaluacionAmbiental(
                        List<EvaluacionAmbientalAprovechamientoEntity> EvaluacionAmbientalAprovechamientoEntity)
                        throws Exception;
        ResultClassEntity eliminarPlanGestionExcel(EvaluacionAmbientalAprovechamientoEntity request) throws Exception ;

        ResultClassEntity registrarPlanGestionExcel(MultipartFile file, String nombreHoja, int numeroFila,
                        int numeroColumna, int idPlanManejo, String codTipoAprovechamiento, String tipoAprovechamiento,
                        String tipoNombreAprovechamiento, int idUsuarioRegistro) throws Exception;

                        
        ResultClassEntity eliminarPlanAccionExcel(EvaluacionAmbientalAprovechamientoEntity request) throws Exception;
   
        ResultClassEntity registrarPlanAccionExcel(MultipartFile file, String nombreHoja, int numeroFila,
                        int numeroColumna, int idPlanManejo, String codTipoAprovechamiento, String tipoAprovechamiento,
                        String tipoNombreAprovechamiento, int idUsuarioRegistro) throws Exception;


        ResultClassEntity eliminarPlanVigilanciaExcel(EvaluacionAmbientalAprovechamientoEntity request) throws Exception;
   

        ResultClassEntity registrarPlanVigilanciaExcel(MultipartFile file, String nombreHoja, int numeroFila,
                        int numeroColumna, int idPlanManejo, String codTipoAprovechamiento, String tipoAprovechamiento,
                        String tipoNombreAprovechamiento, int idUsuarioRegistro) throws Exception;
                        

        ResultClassEntity eliminarPlanContingenciaExcel(EvaluacionAmbientalAprovechamientoEntity request) throws Exception;
   

        ResultClassEntity registrarPlanContingenciaExcel(MultipartFile file, String nombreHoja, int numeroFila,
                        int numeroColumna, int idPlanManejo, String codTipoAprovechamiento, String tipoAprovechamiento,
                        String tipoNombreAprovechamiento, int idUsuarioRegistro) throws Exception;

        List<EvaluacionAmbientalActividadEntity> listarEvaluacionActividadFiltro(
                        EvaluacionAmbientalActividadEntity evaluacionAmbientalActividadEntity) throws Exception;

        ResultClassEntity registrarActividadEvaluacionAmbiental(
                        EvaluacionAmbientalActividadEntity evaluacionAmbientalActividadEntity) throws Exception;

        ResultClassEntity registrarEvaluacionAmbientalDetalleSub(List<EvaluacionAmbientalEntity> list) throws Exception;

        ResultClassEntity registrarEvaluacionAmbientalDetalleSubXls(EvaluacionAmbientalEntity item);

        List<EvaluacionAmbientalDto> listarEvaluacionAmbiental(
                        EvaluacionAmbientalDto EvaluacionAmbientalAprovechamientoEntity) throws Exception;

        ResultClassEntity RegistrarListAprovechamientoEvaluacionAmbiental(
                        List<EvaluacionAmbientalAprovechamientoEntity> valor) throws Exception;

        ResultClassEntity eliminarEvaluacionAmbientalAprovechamiento(EvaluacionAmbientalAprovechamientoEntity valor)
                        throws Exception;

        ResultClassEntity eliminarEvaluacionAmbientalActividad(EvaluacionAmbientalActividadEntity param) throws Exception;
        ResultClassEntity eliminarEvaluacionAmbientalAprovechamientoList(EvaluacionAmbientalAprovechamientoEntity param) throws Exception;
        ResultClassEntity eliminarEvaluacionAmbiental(EvaluacionAmbientalEntity param) throws Exception;

}
