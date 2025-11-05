package pe.gob.serfor.mcsniffs.service;

import java.io.ByteArrayOutputStream;
import java.util.Date;
import java.util.List;
import java.util.Map;

import javax.servlet.http.HttpServletRequest;

import com.lowagie.text.DocumentException;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.multipart.MultipartFile;

import pe.gob.serfor.mcsniffs.dto.planmanejoaprobado.PlanManejoAprobadoRequest;
import pe.gob.serfor.mcsniffs.entity.*;
import pe.gob.serfor.mcsniffs.entity.Dto.Archivo.ArchivoAprovechamientoRequest;
import pe.gob.serfor.mcsniffs.entity.Dto.Contrato.ContratoDto;
import pe.gob.serfor.mcsniffs.entity.Dto.PlanGeneralManejoForestal.PGMFEnvioCorreo;
import pe.gob.serfor.mcsniffs.entity.Parametro.*;
import pe.gob.serfor.mcsniffs.entity.Dto.PlanManejo.PlanManejoCensoForestalDto;
import pe.gob.serfor.mcsniffs.entity.Dto.PlanManejo.PlanManejoCompletarInformacionDto;
import pe.gob.serfor.mcsniffs.entity.Dto.PlanManejo.PlanManejoObtenerContrato;
import pe.gob.serfor.mcsniffs.entity.Dto.PlanManejo.PlanManejoObtenerContratoDetalle;
import pe.gob.serfor.mcsniffs.entity.Dto.PlanManejo.PlanManejoPODto;
import pe.gob.serfor.mcsniffs.entity.Dto.PlanManejoArchivo.PlanManejoArchivoDto;
import pe.gob.serfor.mcsniffs.entity.Dto.PlanManejoEvaluacion.CompiladoPgmfDto;
import pe.gob.serfor.mcsniffs.entity.Dto.PlanManejoEvaluacion.PlanManejoEvaluacionIterDto;



public interface PlanManejoService {

    ResultClassEntity<PlanManejoEntity> ListarPlanManejo(PlanManejoEntity planManejoEntity) throws Exception;

    ResultClassEntity RegistrarPlanManejo(PlanManejoEntity planManejoEntity) throws Exception;
    
    ResultClassEntity registrarPlanManejoAprobado(PlanManejoAprobadoRequest request) throws Exception;

    ResultClassEntity ActualizarPlanManejo(PlanManejoEntity planManejoEntity) throws Exception;

    ResultClassEntity EliminarPlanManejo(PlanManejoEntity planManejoEntity) throws Exception;

    Pageable<List<PlanManejoEntity>> filtrar(Integer idPlanManejo, Integer idTipoPlan,
            String dniElaborador, String nombreTitular, String codigoEstado,
            String tituloHabilitante,
            Integer numPMAprobado,
            String listaContrato,
            Boolean cites,
            Page page) throws Exception;
    String listaIdPlanManejoPorFiltro(Integer idPlanManejo, Integer idTipoPlan,
        String dniElaborador, String nombreTitular,
        String codigoEstado,
        String tituloHabilitante,
        Integer numPMAprobado,
        String listaContrato,
        String listaIdEspecie) throws Exception;
 Pageable<List<PlanManejoEntity>> listarPlanManejoAprobado(Integer idPlanManejo, String codigoEstado,Integer idTipoProceso, Integer idTipoPlan,
            String dniElaborador, String rucComunidad, String nombreTitular, String tituloHabilitante, 
            String numResolucion, 
            String ubigeo, Integer idAutoridadDependencia,String token,
            Page page) throws Exception;
    // Jaqueline DB
    ResultClassEntity registrarEstadoPlanManejo(List<PlanManejoEstadoEntity> obj);

    ResultClassEntity actualizarEstadoPlanManejo(PlanManejoEstadoEntity obj);
    ResultClassEntity actualizarEstadoPlanManejoAprobado(PlanManejoEstadoEntity obj);
    ResultClassEntity actualizarEstadoPlanManejoDetalle(PlanManejoEstadoEntity obj);
    ResultClassEntity actualizarEstadoPlanManejoTH(PlanManejoEstadoEntity obj);

    ResultEntity<PlanManejoEstadoEntity> listarEstadoPlanManejo(PlanManejoEstadoEntity filtro);

    ResultClassEntity ListarPorFiltroPlanManejoArchivo(PlanManejoArchivoEntity request);

    ResultClassEntity regitrarArchivosPlanManejo(Integer idUsuarioRegistro, Integer idPlanManejo,
            String idTipoDocumento, MultipartFile[] attachments) throws Exception;

    ResultClassEntity registrarArchivoPlanManejo(Integer idPlanManejoArchivo, Integer idUsuarioRegistro,
            Integer idPlanManejo, String codTipo, String codTipoDocumento, String subCodTipoDocumento,
            MultipartFile file,String codigo,String numeroDocumento,String observacion) throws Exception;

    ByteArrayResource consolidadoPGMFA(Integer idPlanManejo, String extension) throws Exception;

    ByteArrayResource consolidadoPOCC(Integer idPlanManejo, String extension) throws Exception;

    ByteArrayResource consolidadoPOPAC(Integer idPlanManejo) throws Exception;

    ByteArrayResource consolidadoPFCR(Integer idPermisoForestal) throws Exception;

    ResultClassEntity eliminarPlanManejoArchivo(PlanManejoArchivoDto request) throws Exception;

    ResultClassEntity obtenerPlanManejoArchivo(PlanManejoArchivoDto request) throws Exception;

    ResultClassEntity actualizarPlanManejoArchivo(PlanManejoArchivoDto request) throws Exception;

    ResultClassEntity actualizarPlanManejoArchivoLista(List<PlanManejoArchivoDto> request) throws Exception;

    ResultClassEntity<PlanManejoObtenerContrato> listarPlanManejoContrato(Integer idPlanManejo) throws Exception;

    ResultClassEntity actualizarConformePlanManejoArchivo(Integer idPlanManejo, Integer idUsuarioModificacion)
            throws Exception;

    ResultClassEntity guardarArchivoPlanManejoArchivo(PlanManejoArchivoDto dto, MultipartFile file) throws Exception;

    ResultClassEntity ObtenerPlanManejo(PlanManejoDto plan) throws Exception;
    ResultClassEntity actualizarPlanManejoEstado(PGMFEnvioCorreo request) throws Exception;

    ResultClassEntity<List<PlanManejoObtenerContratoDetalle>> obtenerPlanManejoDetalleContrato(
            PlanManejoArchivoDto filtro);

    ResultClassEntity<List<PlanManejoArchivoDto>> listarPlanManejoListar(Integer idPlanManejo, Integer idArchivo,
            String tipoDocumento, String codigoProceso, String extension) throws Exception;

    ResultClassEntity<List<PlanManejoArchivoDto>> PlanManejoArchivoEntidad(Integer idPlanManejoArchivo)
            throws Exception;

    ResultClassEntity<PlanManejoArchivoEntity> listarPlanManejoAnexoArchivo(PlanManejoArchivoEntity filtro)
            throws Exception;

    ResultClassEntity registrarPlanManejoContrato(PlanManejoContratoEntity obj) throws Exception;

    ResultClassEntity obtenerPlanManejoContrato(PlanManejoContratoEntity planManejoContratoEntity) throws Exception;
    ResultClassEntity obtenerPlanManejoAprobadoContrato(PlanManejoContratoEntity planManejoContratoEntity,String token) throws Exception;
    ResultClassEntity validarNroPlanOperativo(PlanManejoObtenerContrato request) throws Exception;
    ResultClassEntity listarPorFiltroPlanManejoContrato(ContratoDto request) throws Exception;

    ResultClassEntity listarPorPlanManejoTipoBosque(Integer idPlanDeManejo, String tipoPlan, String idTipoBosque);

    ResultClassEntity<PlanManejoDto> DatosGeneralesPlan(Integer idPlanManejo) throws Exception;

    ResultClassEntity listarPorPlanManejoTipoBosque(Integer idPlanDeManejo, String tipoPlan);
    ResultClassEntity listarPorPlanManejoBloqueQuinquenal(Integer idPlanDeManejo);
    ByteArrayResource consolidadoPMFIC(Integer idPlanManejo) throws Exception;

    ByteArrayResource consolidadoAnexosPMFIC(Integer idPlanManejo) throws Exception;

    ByteArrayResource consolidadoAnexosPOPAC(Integer idPlanManejo) throws Exception;

    List<RegistroTabEntity> listarTabsRegistrados(RegistroTabEntity param) throws Exception;

    ByteArrayResource descargarFormatoPlantacionesForestales() throws Exception;

    ByteArrayResource descargarPlantillaFormatoFiscalizacion2() throws Exception;

    //ByteArrayResource consolidadoPOAC_Resumido(Integer idPlanManejo) throws Exception;

    ByteArrayResource consolidadoPMFIC_Resumido(Integer idPlanManejo) throws Exception;

    ByteArrayResource consolidadoPOPAC_Resumido(Integer idPlanManejo) throws Exception;

    ResultEntity<PlanManejoInformacionEntity> obtenerInformacionPlan(Integer idPlanManejo, String tipoPlan)
            throws Exception;

    //ResultArchivoEntity plantillaInformeGeneral(Integer idPlanManejo) throws Exception;

    List<DivisionAdministrativaEntity> listarDivisionAdministrativa(DivisionAdministrativaEntity param)
            throws Exception;

    ResultEntity<PlanManejoEntity> obtenerPlanesManejoTitular(String nroDocumento, String tipoDocumento)
            throws Exception;

    ResultClassEntity listarPlanManejoOfCensoForestal(PlanManejoCensoForestalDto item) throws Exception;
    ResultClassEntity obtenerContratoPlanManejoPorFiltro(PlanGeneralManejoForestalEntity planmanejo) throws Exception;
    ResultClassEntity registrarPlanManejoPO(PlanManejoPODto request) throws Exception;
    ResultClassEntity registrarPlanManejoCompletarInformacion(PlanManejoCompletarInformacionDto request);
    ResultEntity<PlanManejoCompletarInformacionDto> listarPlanManejoCompletarInformacion(PlanManejoCompletarInformacionDto filtro);

    ResultClassEntity actualizarPlanManejoPO(PlanManejoPODto request) throws Exception;
    ResultClassEntity actualizarPlanManejoAprobadoPO(PlanManejoPODto request) throws Exception;
    ResultClassEntity listarDocumentoTupa(PlanManejoArchivoEntity request);
    ResultClassEntity validarcitePorPlanManejo(Integer idPlanManejo, String token) throws Exception;

   ResultClassEntity actualizarPlanManejoPdf(PlanManejoEntity planManejoEntity) throws Exception;
   ResultClassEntity<PlanManejoEntity> ListarPlanManejoPdfs(PlanManejoEstadoEntity planManejoEntity) throws Exception;

   ResultClassEntity listarTipoPlanByTH(int idContrato) throws Exception;
   ResultClassEntity listarPorFiltroPlanManejoArchivoAprovechamiento(ArchivoAprovechamientoRequest request);


}
