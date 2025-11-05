package pe.gob.serfor.mcsniffs.repository;

import java.util.Date;
import java.util.List;

import pe.gob.serfor.mcsniffs.dto.planmanejoaprobado.PlanManejoAprobadoRequest;
import pe.gob.serfor.mcsniffs.entity.*;
import pe.gob.serfor.mcsniffs.entity.Parametro.*;
import pe.gob.serfor.mcsniffs.entity.Dto.Archivo.ArchivoAprovechamientoRequest;
import pe.gob.serfor.mcsniffs.entity.Dto.PlanManejo.PlanManejoCensoForestalDto;
import pe.gob.serfor.mcsniffs.entity.Dto.PlanManejo.PlanManejoCompletarInformacionDto;
import pe.gob.serfor.mcsniffs.entity.Dto.PlanManejoArchivo.PlanManejoArchivoDto;

public interface PlanManejoRepository {

        ResultClassEntity RegistrarPlanManejo(PlanManejoEntity planManejoEntity) throws Exception;
        PlanManejoEntity registrarPlanManejoAprobado(PlanManejoAprobadoRequest planManejoEntity) throws Exception;

        ResultClassEntity ListarPlanManejo(PlanManejoEntity planManejoEntity) throws Exception;

        ResultClassEntity ActualizarPlanManejo(PlanManejoEntity planManejoEntity) throws Exception;
        ResultClassEntity EliminarPlanManejo(PlanManejoEntity planManejoEntity) throws Exception;
        Pageable<List<PlanManejoEntity>> filtrar(Integer idPlanManejo, Integer idTipoPlan,
                        String dniElaborador, String nombreTitular,
                        String codigoEstado,
                        String tituloHabilitante,
                        Integer numPMAprobado,
                        String listaContrato,
                        String listaIdPlanManejo,
                        Page page) throws Exception;
        String listaIdPlanManejoPorFiltro(Integer idPlanManejo, Integer idTipoPlan,
                        String dniElaborador, String nombreTitular,
                        String codigoEstado,
                        String tituloHabilitante,
                        Integer numPMAprobado,
                        String listaContrato,
                        String listaIdEspecie) throws Exception;

                        
        Pageable<List<PlanManejoEntity>> filtrarEval(Integer idPlanManejo, Integer idTipoPlan, String dniElaborador,
                                                     String nombreTitular, String codigoEstado, String codigoUnico, String fechaPresentacion, Page p,
                                                     Integer idAutoridadDependencia, String ubigeos, String fechaRecepcion) throws Exception;

        Pageable<List<PlanManejoEntity>> listarPlanManejoAprobado(Integer idPlanManejo,String codigoEstado, Integer idTipoProceso, Integer idTipoPlan,
                        String dniElaborador, String rucComunidad, String nombreTitular, String tituloHabilitante, 
                        String numResolucion, 
                        String ubigeo, Integer idAutoridadDependencia,
                        Page page) throws Exception;
        // Jaqueline DB
        ResultClassEntity registrarEstadoPlanManejo(PlanManejoEstadoEntity obj);

        ResultClassEntity actualizarEstadoPlanManejo(PlanManejoEstadoEntity obj);
        ResultClassEntity actualizarEstadoPlanManejoAprobado(PlanManejoEstadoEntity obj);
        ResultClassEntity actualizarEstadoPlanManejoDetalle(PlanManejoEstadoEntity obj);
        ResultClassEntity actualizarEstadoPlanManejoTH(PlanManejoEstadoEntity obj);

        ResultEntity<PlanManejoEstadoEntity> listarEstadoPlanManejo(PlanManejoEstadoEntity filtro);

        ResultClassEntity ListarPorFiltroPlanManejoArchivo(PlanManejoArchivoEntity request);

        public ResultClassEntity eliminarPlanManejoArchivo(PlanManejoArchivoDto request);
        public ResultClassEntity obtenerPlanManejoArchivo(PlanManejoArchivoDto request);

        public ResultClassEntity actualizarPlanManejoArchivo(PlanManejoArchivoDto request);

        ResultClassEntity actualizarPlanManejoEstado(PlanManejoDto request);

        public ResultClassEntity obtenerPlanManejoTitular(Integer idPlanManejo);

        ResultClassEntity listarPlanManejoContrato(Integer idPlanManejo) throws Exception;

        ResultClassEntity obtenerArchivoVerificacionCampo(Integer idPlanManejo) throws Exception;

        ResultClassEntity obtenerArchivoSolicitudOpinion(Integer idPlanManejoEvaluacion) throws Exception;

        ResultClassEntity actualizarConformePlanManejoArchivo(PlanManejoArchivoDto request);

        ResultClassEntity actualizarArchivoPlanManejoArchivo(PlanManejoArchivoDto request);

        ResultClassEntity ObtenerPlanManejo(PlanManejoDto plan) throws Exception;

        ResultClassEntity obtenerPlanManejoDetalleContrato(PlanManejoArchivoDto request);

        List<PlanManejoArchivoDto> listarPlanManejoConArchivoListar(Integer idPlanManejo, Integer idArchivo, String tipoDocumento,
                        String codigoProceso, String extension) throws Exception;

        List<PlanManejoArchivoDto> listarPlanManejoArchivoTipoDocumentoListar(Integer idPlanManejo, Integer idArchivo,
        String tipoDocumento, String codigoProceso, String extension) throws Exception;


        List<PlanManejoArchivoDto> PlanManejoArchivoEntidad(Integer idPlanManejoArchivo) throws Exception;

        ResultClassEntity listarPlanManejoAnexoArchivo(PlanManejoArchivoEntity filtro) throws Exception;

        ResultClassEntity listarPorPlanManejoTipoBosque(Integer idPlanDeManejo, String tipoPlan, String idTipoBosque);

        ResultClassEntity<PlanManejoDto> DatosGeneralesPlan(Integer idPlanManejo) throws Exception;

        ResultClassEntity listarPorPlanManejoTipoBosque(Integer idPlanDeManejo, String tipoPlan);
        ResultClassEntity<List<ParametroValorEntity>> listarPorPlanManejoBloqueQuinquenal(Integer idPlanDeManejo);
        List<RegistroTabEntity> listarTabsRegistrados(RegistroTabEntity param) throws Exception;

        ResultEntity<PlanManejoInformacionEntity> obtenerInformacionPlan(Integer idPlanManejo, String tipoPlan)
                        throws Exception;

        List<DivisionAdministrativaEntity> listarDivisionAdministrativa(DivisionAdministrativaEntity param)
                        throws Exception;

        ResultEntity<PlanManejoEntity> obtenerPlanesManejoTitular(String nroDocumento, String tipoDocumento)
                        throws Exception;

        ResultClassEntity listarPlanManejoOfCensoForestal(PlanManejoCensoForestalDto item) throws Exception;
        ResultClassEntity registrarPlanManejoCompletarInformacion(PlanManejoCompletarInformacionDto obj);

        ResultEntity<PlanManejoCompletarInformacionDto> listarPlanManejoCompletarInformacion(PlanManejoCompletarInformacionDto filtro);

        ResultClassEntity listarDocumentoTupa(PlanManejoArchivoEntity request);

        ResultClassEntity listarEspecieForesltaPorPlanManejo(Integer idPlanManejo);

        ResultClassEntity actualizarPlanManejoPdf(PlanManejoEntity planManejoEntity) throws Exception;

        ResultClassEntity ListarPlanManejoPdfs(PlanManejoEstadoEntity planManejoEntity) throws Exception;
        
        ResultClassEntity listarTipoPlanByTH(int idContrato) throws Exception;
        ResultClassEntity listarPorFiltroPlanManejoArchivoAprovechamiento(ArchivoAprovechamientoRequest request);

}