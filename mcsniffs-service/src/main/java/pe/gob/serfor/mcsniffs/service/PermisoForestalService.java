package pe.gob.serfor.mcsniffs.service;

import java.util.List;

import pe.gob.serfor.mcsniffs.entity.CodigoCifradoEntity;
import pe.gob.serfor.mcsniffs.entity.PermisoForestalDto;
import pe.gob.serfor.mcsniffs.entity.PermisoForestalEntity;
import pe.gob.serfor.mcsniffs.entity.PermisoForestalPlanManejoEntity;
import pe.gob.serfor.mcsniffs.entity.ResultArchivoEntity;
import pe.gob.serfor.mcsniffs.entity.ResultClassEntity;
import pe.gob.serfor.mcsniffs.entity.ResultEntity;
import pe.gob.serfor.mcsniffs.entity.SolicitudEntity;
import pe.gob.serfor.mcsniffs.entity.SolicitudRequestEntity;
import pe.gob.serfor.mcsniffs.entity.SolicitudSANArchivoEntity;
import pe.gob.serfor.mcsniffs.entity.ValidacionRequisitoEntity;
import pe.gob.serfor.mcsniffs.entity.Parametro.Page;
import pe.gob.serfor.mcsniffs.entity.Parametro.Pageable;

public interface PermisoForestalService {

    ResultClassEntity ObtenerPersonaPorUsuario(Integer idUsuario);

    ResultClassEntity obtenerSolicitudPorAccesoSolicitud(Integer idSolicitud, Integer idSolicitudAcceso);

    ResultClassEntity registrarSolicitudPorAccesoSolicitud(SolicitudRequestEntity solicitudRequestEntity);

    ResultClassEntity editarSolicitudPorAccesoSolicitud(SolicitudRequestEntity solicitudRequestEntity);

    //ResultClassEntity ListarPermisosForestales(SolicitudEntity request);

    ResultEntity RegistrarPermisosForestales(SolicitudEntity request);


    ResultEntity ObtenerPermisosForestales(SolicitudEntity request);

    ResultClassEntity validarRequisitoSolicitud(ValidacionRequisitoEntity entity);

    ResultClassEntity<ValidacionRequisitoEntity> evaluarRequisitoSolicitud(ValidacionRequisitoEntity entity);

    ResultClassEntity obtenerSolicitudValidacionPorSeccion(ValidacionRequisitoEntity entity);

    ResultClassEntity obtenerSolicitudValidacionPorSolicitud(ValidacionRequisitoEntity entity);

    ResultClassEntity obtenerSolicitudEvaluacionPorSolicitud(ValidacionRequisitoEntity entity);

    ResultClassEntity<Boolean> envioSolicitudEvaluacion(ValidacionRequisitoEntity entity);

    Pageable<List<PermisoForestalEntity>> filtrar(Integer idPermisoForestal, Integer idTipoProceso, Integer idTipoPermiso, String codEstado,
                                                  String codTipoPersona, String codTipoActor, String codTipoCncc, String numeroDocumento,
                                                  String nombrePersona, String razonSocial,Integer idUsuarioRegistro, Page page, String perfil) throws Exception;

    /*Pageable<List<PermisoForestalEntity>> filtrarEval(Integer idPermisoForestal, Integer idTipoProceso, Integer idTipoPermiso,
                                                      String fechaRegistro, String codigoEstado, String codigoPerfil, Page page, Integer idUsuario) throws Exception;*/

    ResultClassEntity registrarPermisoForestal(PermisoForestalEntity obj) throws Exception;

    ResultClassEntity actualizarEstadoPermisoForestal(PermisoForestalEntity obj) throws Exception;

    //ResultClassEntity registrarInformacionGeneral(InformacionGeneralPermisoForestalEntity obj) throws Exception;

    //ResultClassEntity<InformacionGeneralPermisoForestalEntity> listarInformacionGeneral(InformacionGeneralPermisoForestalEntity obj) throws Exception;
    ResultClassEntity<CodigoCifradoEntity> codigoCifrado(CodigoCifradoEntity obj) throws Exception;


    ResultClassEntity RegistrarArchivo(List<SolicitudSANArchivoEntity> list) throws Exception;
    List<SolicitudSANArchivoEntity> ListarArchivo(SolicitudSANArchivoEntity param) throws Exception;
    ResultClassEntity EliminarArchivo(SolicitudSANArchivoEntity solicitudSANArchivoEntity) throws Exception;

    ResultClassEntity listarPorFiltroPlanManejo(String nroDocumento, String codTipoPlan) throws Exception;
    ResultClassEntity registrarPermisoForestalPlanManejo(List<PermisoForestalPlanManejoEntity> items) throws Exception;
    ResultClassEntity listarPermisoForestalPlanManejo (PermisoForestalPlanManejoEntity item) throws Exception;
    ResultClassEntity eliminarPermisoForestalPlanManejo(PermisoForestalPlanManejoEntity item) throws Exception;

    ResultArchivoEntity descargarPlantillaFormatoPermiso() throws Exception;
    ResultArchivoEntity descargarPlantillaResolAprobacion() throws Exception;
    ResultArchivoEntity descargarPlantillaResolDesAprobacion() throws Exception;
    ResultClassEntity permisoForestalActualizarRemitido(PermisoForestalPlanManejoEntity request)throws Exception;
    //ResultArchivoEntity plantillaPermisosForestales(Integer idPermisoForestal) throws Exception;
    ResultClassEntity actualizarPermisoForestal(PermisoForestalEntity obj) throws Exception;
    ResultClassEntity actualizarTramitePermisoForestal(PermisoForestalEntity obj) throws Exception;
    //ResultClassEntity enviarSolicitud(PermisoForestalEntity obj) throws Exception;
    //ByteArrayResource declaracionJuradaPermisosForestales(Integer id) throws Exception;
    ResultClassEntity eliminarPermisoForestal(PermisoForestalDto item) throws Exception;
    Pageable<List<PermisoForestalDto>> filtrarPermiso(Integer idtTituloHabilitante, String tipoPermiso,
    String tipoPersona, String razonSocial, String nombres, String codEstado, Integer idUsuarioRegistro, Page p,
    String perfil) throws Exception;
}



