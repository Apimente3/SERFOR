package pe.gob.serfor.mcsniffs.service.impl;

import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.util.List;

import org.apache.commons.io.FileUtils;
import org.apache.poi.xwpf.usermodel.XWPFDocument;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import pe.gob.serfor.mcsniffs.entity.CodigoCifradoEntity;
import pe.gob.serfor.mcsniffs.entity.EmailEntity;
import pe.gob.serfor.mcsniffs.entity.LogAuditoriaEntity;
import pe.gob.serfor.mcsniffs.entity.PermisoForestalDto;
import pe.gob.serfor.mcsniffs.entity.PermisoForestalEntity;
import pe.gob.serfor.mcsniffs.entity.PermisoForestalPlanManejoEntity;
import pe.gob.serfor.mcsniffs.entity.PersonaEntity;
import pe.gob.serfor.mcsniffs.entity.ResultArchivoEntity;
import pe.gob.serfor.mcsniffs.entity.ResultClassEntity;
import pe.gob.serfor.mcsniffs.entity.ResultEntity;
import pe.gob.serfor.mcsniffs.entity.SolicitudEntity;
import pe.gob.serfor.mcsniffs.entity.SolicitudMovimientoFlujoEntity;
import pe.gob.serfor.mcsniffs.entity.SolicitudRequestEntity;
import pe.gob.serfor.mcsniffs.entity.SolicitudSANArchivoEntity;
import pe.gob.serfor.mcsniffs.entity.ValidacionRequisitoEntity;
import pe.gob.serfor.mcsniffs.entity.Parametro.Page;
import pe.gob.serfor.mcsniffs.entity.Parametro.Pageable;
import pe.gob.serfor.mcsniffs.repository.FileServerRepository;
import pe.gob.serfor.mcsniffs.repository.OtorgamientoRepository;
import pe.gob.serfor.mcsniffs.repository.PermisoForestalRepository;
import pe.gob.serfor.mcsniffs.repository.TituloHabilitanteRepository;
import pe.gob.serfor.mcsniffs.repository.util.LogAuditoria;
import pe.gob.serfor.mcsniffs.service.EmailService;
import pe.gob.serfor.mcsniffs.service.LogAuditoriaService;
import pe.gob.serfor.mcsniffs.service.PermisoForestalService;

@Service
public class PermisoForestalServiceImpl implements PermisoForestalService {

	
	
	
    @Autowired
    private PermisoForestalRepository forestalRepository;

    //@Autowired
    //private ArchivoSolicitudRepository archivoSolicitudRepository;

    @Autowired
    private FileServerRepository fileServerRepository;

    //@Autowired
    //private SolicitudMovimientoFlujoRepository movimientoFlujoRepository;

    @Autowired
    private EmailService emailService;

    @Autowired
    LogAuditoriaService logAuditoriaService;

    @Autowired
    private TituloHabilitanteRepository tituloHabilitanteRepository;

    @Autowired
    private OtorgamientoRepository otorgamientoRepository;


    @Override
    public ResultClassEntity ObtenerPersonaPorUsuario(Integer idUsuario) {
        PersonaEntity personaEntity = new PersonaEntity();
        personaEntity.setIdUsuario(idUsuario);
        return forestalRepository.ObtenerPersonaPorUsuario(personaEntity);
    }

    @Override
    public ResultClassEntity obtenerSolicitudPorAccesoSolicitud(Integer idSolicitud, Integer idSolicitudAcceso) {
        return forestalRepository.obtenerSolicitudPorAccesoSolicitud(idSolicitud, idSolicitudAcceso);
    }

    @Override
    public ResultClassEntity registrarSolicitudPorAccesoSolicitud(SolicitudRequestEntity solicitudRequestEntity) {
        return forestalRepository.registrarSolicitudPorAccesoSolicitud(solicitudRequestEntity);
    }

    @Override
    public ResultClassEntity editarSolicitudPorAccesoSolicitud(SolicitudRequestEntity solicitudRequestEntity) {
        return forestalRepository.editarSolicitudPorAccesoSolicitud(solicitudRequestEntity);
    }

    /*
    @Override
    public ResultClassEntity ListarPermisosForestales(SolicitudEntity request) {
        // TODO Auto-generated method stub
        return forestalRepository.ListarPermisosForestales(request);
    }*/

    @Override
    public ResultEntity RegistrarPermisosForestales(SolicitudEntity request) {
        // TODO Auto-generated method stub
        return forestalRepository.RegistrarPermisosForestales(request);
    }


    @Override
    public ResultEntity ObtenerPermisosForestales(SolicitudEntity request) {
        // TODO Auto-generated method stub
        return forestalRepository.ObtenerPermisosForestales(request);
    }

    @Override
    public ResultClassEntity validarRequisitoSolicitud(ValidacionRequisitoEntity entity) {
        return forestalRepository.validarRequisitoSolicitud(entity);
    }

    @Override
    public ResultClassEntity obtenerSolicitudValidacionPorSeccion(ValidacionRequisitoEntity entity) {
        return forestalRepository.obtenerSolicitudValidacionPorSeccion(entity);
    }

    @Override
    public ResultClassEntity obtenerSolicitudValidacionPorSolicitud(ValidacionRequisitoEntity entity) {
        return forestalRepository.obtenerSolicitudValidacionPorSolicitud(entity);
    }

    @Override
    public ResultClassEntity obtenerSolicitudEvaluacionPorSolicitud(ValidacionRequisitoEntity entity) {
        return forestalRepository.obtenerSolicitudEvaluacionPorSolicitud(entity);
    }

    @Override
    public ResultClassEntity<Boolean> envioSolicitudEvaluacion(ValidacionRequisitoEntity entity) {
        ResultClassEntity<Boolean> result = new ResultClassEntity<>();
        SolicitudMovimientoFlujoEntity movimientoFlujoEntity = new SolicitudMovimientoFlujoEntity();
        EmailEntity emailModel = new EmailEntity();
        StringBuilder builder = new StringBuilder();
        builder.append("<p>Estimado <strong>" + entity.getNombrePersonaSolicitud().concat(" ").concat(entity.getApellidoPersonaSolicitud()) + "</strong>, ");
        builder.append("se ha observado la solicitud Nro. ");
        builder.append(entity.getIdSolicitud());
        builder.append(" registrada por Ud.");
        emailModel.setContent(builder.toString());
        String[] mails =new String[0];
        mails[0]=entity.getEmailPersonaSolicitud().trim();
        emailModel.setEmail(mails);
        emailModel.setSubject("Mensaje de Solicitud");
        boolean boolEnvioCorreo = emailService.sendEmail(emailModel);
        if (boolEnvioCorreo) {
            result.setData(boolEnvioCorreo);
            result.setSuccess(true);
            result.setMessage("Se envio el correo.");

            movimientoFlujoEntity.setIdSolicitud(entity.getIdSolicitud());
            movimientoFlujoEntity.setTipoValidacion(entity.getTipovalidacion());
            movimientoFlujoEntity.setFlagObservado(entity.getFlagObservado());
            movimientoFlujoEntity.setIdUsuarioRegistro(entity.getIdUsuarioRegistro());
            //movimientoFlujoRepository.registroSolicitudMovimientoFlujo(movimientoFlujoEntity);
        } else {
            result.setData(boolEnvioCorreo);
            result.setSuccess(false);
            result.setMessage("No se envio el correo.");
        }

        return result;
    }

    @Override
    public ResultClassEntity evaluarRequisitoSolicitud(ValidacionRequisitoEntity entity) {
        return forestalRepository.evaluarRequisitoSolicitud(entity);
    }

    @Override
    public Pageable<List<PermisoForestalEntity>> filtrar(Integer idPermisoForestal, Integer idTipoProceso, Integer idTipoPermiso,
            String codEstado, String codTipoPersona, String codTipoActor, String codTipoCncc, String numeroDocumento,
            String nombrePersona, String razonSocial, Integer idUsuarioRegistro, Page page, String perfil) throws Exception {
        return forestalRepository.filtrar(idPermisoForestal, idTipoProceso, idTipoPermiso, codEstado, codTipoPersona,
                codTipoActor, codTipoCncc, numeroDocumento, nombrePersona, razonSocial,idUsuarioRegistro, page, perfil);
    }

        @Override
    public Pageable<List<PermisoForestalDto>> filtrarPermiso(Integer idtTituloHabilitante, String tipoPermiso,
    String tipoPersona, String razonSocial, String nombres, String codEstado, Integer idUsuarioRegistro, Page p,
    String perfil) throws Exception {
        return forestalRepository.filtrarPermisoForestal(idtTituloHabilitante, tipoPermiso,
        tipoPersona, razonSocial, nombres, codEstado, idUsuarioRegistro, p,
        perfil);
    }
    /*
    @Override
    public Pageable<List<PermisoForestalEntity>> filtrarEval(Integer idPermisoForestal, Integer idTipoProceso, Integer idTipoPermiso,
                                                             String fechaRegistro, String codigoEstado, String codigoPerfil, Page page, Integer idUsuario) throws Exception {
        return forestalRepository.filtrarEval(idPermisoForestal, idTipoProceso, idTipoPermiso, fechaRegistro, codigoEstado, codigoPerfil, page, idUsuario);
    }*/

    @Override
    public ResultClassEntity registrarPermisoForestal(PermisoForestalEntity obj) throws Exception {



        ResultClassEntity resultClassEntity = forestalRepository.registrarPermisoForestal(obj);

        LogAuditoriaEntity logAuditoriaEntity = new LogAuditoriaEntity(
                LogAuditoria.Table.T_MVC_PERMISOFORESTAL,
                LogAuditoria.REGISTRAR,
                LogAuditoria.DescripcionAccion.Registrar.T_MVC_PERMISOFORESTAL + resultClassEntity.getCodigo(),
                obj.getIdUsuarioRegistro());

        logAuditoriaService.RegistrarLogAuditoria(logAuditoriaEntity);

        return resultClassEntity;
    }

    @Override
    public ResultClassEntity actualizarEstadoPermisoForestal(PermisoForestalEntity obj) throws Exception {
        return forestalRepository.actualizarEstadoPermisoForestal(obj);
    }
    /*
    @Override
    public ResultClassEntity registrarInformacionGeneral(InformacionGeneralPermisoForestalEntity obj) throws Exception {
        return forestalRepository.registrarInformacionGeneral(obj);
    }*/
    /*
    @Override
    public ResultClassEntity<InformacionGeneralPermisoForestalEntity> listarInformacionGeneral(InformacionGeneralPermisoForestalEntity filtro) throws Exception {
        return forestalRepository.listarInformacionGeneral(filtro);
    }*/

    @Override
    public ResultClassEntity<CodigoCifradoEntity> codigoCifrado(CodigoCifradoEntity filtro) throws Exception {
        return forestalRepository.codigoCifrado(filtro);
    }

    @Override
    public ResultClassEntity RegistrarArchivo(List<SolicitudSANArchivoEntity> list) throws Exception {
        return forestalRepository.RegistrarArchivo(list);
    }

    @Override
    public List<SolicitudSANArchivoEntity> ListarArchivo(SolicitudSANArchivoEntity param) throws Exception {
        return forestalRepository.ListarArchivo(param);
    }


    @Override
    public ResultClassEntity EliminarArchivo(SolicitudSANArchivoEntity param) throws Exception {
        return  forestalRepository.EliminarArchivo(param);
    }
    
    /**
     * @autor: Danny Nazario [03-01-2022]
     * @modificado:
     * @descripción: { Lista Plan Manejo por filtro }
     * @param: ParametroEntity
     * @return: ResponseEntity<ResponseVO>
     */
    @Override
    public ResultClassEntity listarPorFiltroPlanManejo(String nroDocumento, String codTipoPlan) throws Exception {
        return forestalRepository.listarPorFiltroPlanManejo(nroDocumento, codTipoPlan);
    }

    /**
     * @autor: Danny Nazario [03-01-2022]
     * @modificado:
     * @descripción: { Registrar Permiso Forestal - Plan Manejo }
     * @param: PermisoForestalPlanManejoEntity
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public ResultClassEntity registrarPermisoForestalPlanManejo(List<PermisoForestalPlanManejoEntity> items) throws Exception {
        ResultClassEntity result = new ResultClassEntity<>();
        items.forEach((item) -> {
            try {
                forestalRepository.registrarPermisoForestalPlanManejo(item);
            } catch (Exception e) {
                result.setSuccess(false);
                result.setMessage("Ocurrió un error");
               
                e.printStackTrace();
            }
        });
        result.setMessage("Se registró correctamente.");
        result.setSuccess(true);
        return result;
    }

    /**
     * @autor: Danny Nazario [03-01-2022]
     * @modificado:
     * @descripción: { Listar Permiso Forestal - Plan Manejo }
     * @param: PermisoForestalPlanManejoEntity
     */
    @Override
    public ResultClassEntity listarPermisoForestalPlanManejo(PermisoForestalPlanManejoEntity item) throws Exception {
        return forestalRepository.listarPermisoForestalPlanManejo(item);
    }

    /**
     * @autor: Danny Nazario [03-01-2022]
     * @modificado:
     * @descripción: { Eliminar Permiso Forestal - Plan Manejo }
     * @param: PermisoForestalPlanManejoEntity
     */
    @Override
    public ResultClassEntity eliminarPermisoForestalPlanManejo(PermisoForestalPlanManejoEntity item) throws Exception {
        return forestalRepository.eliminarPermisoForestalPlanManejo(item);
    }
    @Override
    public ResultClassEntity permisoForestalActualizarRemitido(PermisoForestalPlanManejoEntity request)throws Exception{


        LogAuditoriaEntity logAuditoriaEntity = new LogAuditoriaEntity(
                LogAuditoria.Table.T_MVC_PERMISOFORESTAL,
                LogAuditoria.ACTUALIZAR,
                LogAuditoria.DescripcionAccion.Actualizar.T_MVC_PERMISOFORESTAL + request.getIdPermisoForestal(),
                request.getIdUsuarioModificacion());

        logAuditoriaService.RegistrarLogAuditoria(logAuditoriaEntity);


        return forestalRepository.permisoForestalActualizarRemitido(request);
    }
    @Override
    public ResultArchivoEntity descargarPlantillaFormatoPermiso() throws Exception {

        ResultArchivoEntity result = new ResultArchivoEntity();
        InputStream inputStream = getClass().getClassLoader().getResourceAsStream("/PermisosForestal/PlantillaFormatoPermiso.docx");
        File fileCopi = File.createTempFile("PlantillaFormatoPermiso",".docx");
        FileUtils.copyInputStreamToFile(inputStream, fileCopi);
        byte[] fileContent = Files.readAllBytes(fileCopi.toPath());
        result.setArchivo(fileContent);
        result.setNombeArchivo("PlantillaFormatoPermiso.docx");
        result.setContenTypeArchivo("application/octet-stream");
        result.setSuccess(true);    
        result.setIsSuccess(true);
        return result;
    }

    @Override
    public ResultArchivoEntity descargarPlantillaResolAprobacion() throws Exception {


        ResultArchivoEntity result = new ResultArchivoEntity();
        InputStream inputStream = getClass().getClassLoader().getResourceAsStream("/PermisosForestal/PlantillaResolucionAprobacion.docx");
        File fileCopi = File.createTempFile("PlantillaResolucionAprobacion",".docx");
        FileUtils.copyInputStreamToFile(inputStream, fileCopi);
        byte[] fileContent = Files.readAllBytes(fileCopi.toPath());
        result.setArchivo(fileContent);
        result.setNombeArchivo("PlantillaResolucionAprobacion.docx");
        result.setContenTypeArchivo("application/octet-stream");
        result.setSuccess(true);
        result.setIsSuccess(true);

        return result;
    }

    @Override
    public ResultArchivoEntity descargarPlantillaResolDesAprobacion() throws Exception {

        ResultArchivoEntity result = new ResultArchivoEntity();
        InputStream inputStream = getClass().getClassLoader().getResourceAsStream("/PermisosForestal/PlantillaResolucionDesaprobacion.docx");
        File fileCopi = File.createTempFile("PlantillaResolucionDesaprobacion",".docx");
        FileUtils.copyInputStreamToFile(inputStream, fileCopi);
        byte[] fileContent = Files.readAllBytes(fileCopi.toPath());
        result.setArchivo(fileContent);
        result.setNombeArchivo("PlantillaResolucionDesaprobacion.docx");
        result.setContenTypeArchivo("application/octet-stream");
        result.setSuccess(true);
        result.setIsSuccess(true);

        return result;
    }

    private XWPFDocument getDoc(String nameFile) throws NullPointerException, IOException {
        InputStream file = getClass().getClassLoader().getResourceAsStream(nameFile);
        return new XWPFDocument(file);
    }



    /*
    @Override
    public ResultArchivoEntity plantillaPermisosForestales(Integer idPermisoForestal) throws Exception {

        XWPFDocument doc = getDoc("formatoPlantillaPermisos.docx");
        List<InformacionGeneralPermisoForestalEntity> listaSol=new ArrayList<>();
        InformacionGeneralPermisoForestalEntity pfcr = new InformacionGeneralPermisoForestalEntity();
        pfcr.setCodTipoInfGeneral("PFCR");
        pfcr.setIdPermisoForestal(idPermisoForestal);
        pfcr.setIdInfGeneral(null);
        ResultClassEntity<InformacionGeneralPermisoForestalEntity>lstInfPermisoForestal= listarInformacionGeneral(pfcr);

        List <InformacionGeneralPermisoForestalEntity> lista = (List<InformacionGeneralPermisoForestalEntity>) lstInfPermisoForestal.getData();

        DocUtilPermisos.setearInfoPermiso(lista, doc);


        ByteArrayOutputStream b = new ByteArrayOutputStream();
        doc.write(b);
        doc.close();

        ResultArchivoEntity word = new ResultArchivoEntity();
        word.setNombeArchivo("formatoPlantillaPermisos.docx");
        word.setTipoDocumento("Permiso");
        word.setArchivo(b.toByteArray());
        word.setSuccess(true);
        word.setIsSuccess(true);

        return word;
    }*/
    @Override
    public  ResultClassEntity actualizarPermisoForestal(PermisoForestalEntity obj) throws Exception {

        LogAuditoriaEntity logAuditoriaEntity = new LogAuditoriaEntity(
                LogAuditoria.Table.T_MVC_PERMISOFORESTAL,
                LogAuditoria.ACTUALIZAR,
                LogAuditoria.DescripcionAccion.Actualizar.T_MVC_PERMISOFORESTAL + obj.getIdPermisoForestal(),
                obj.getIdUsuarioRegistro());

        logAuditoriaService.RegistrarLogAuditoria(logAuditoriaEntity);

        return forestalRepository.actualizarPermisoForestal(obj);
    }

    @Override
    public  ResultClassEntity actualizarTramitePermisoForestal(PermisoForestalEntity obj) throws Exception {

        LogAuditoriaEntity logAuditoriaEntity = new LogAuditoriaEntity(
                LogAuditoria.Table.T_MVC_PERMISOFORESTAL,
                LogAuditoria.ACTUALIZAR,
                LogAuditoria.DescripcionAccion.Actualizar.T_MVC_PERMISOFORESTAL + obj.getIdPermisoForestal(),
                obj.getIdUsuarioRegistro());

        logAuditoriaService.RegistrarLogAuditoria(logAuditoriaEntity);

        return forestalRepository.actualizarTramitePermisoForestal(obj);
    }
    /*
    @Override
    public ResultClassEntity enviarSolicitud(PermisoForestalEntity obj) throws Exception {
        ResultClassEntity result = new ResultClassEntity<>();

        PermisoForestalEntity params = new PermisoForestalEntity();
        params.setIdPermisoForestal(obj.getIdPermisoForestal());

        Pageable<List<PermisoForestalEntity>> rsSolicitud = forestalRepository.filtrar(params.getIdPermisoForestal(), null, null, null, null,
                null,null,null,null,null,null, new Page(),null);

        List<PermisoForestalEntity> lsSol = (List<PermisoForestalEntity>) rsSolicitud.getData();
        PermisoForestalEntity regSol = lsSol.get(0);

        String asuntoMail = "";
        String mensajeMail = "";

        PermisoForestalEntity objActualizar = null;

        switch (obj.getTipoEnvio()) {

            case "ENVIARSC": // Presentada

                objActualizar = new PermisoForestalEntity();
                objActualizar.setIdPermisoForestal(obj.getIdPermisoForestal());
                objActualizar.setCodigoEstado("EPSFPRES");
                objActualizar.setObservacion(regSol.getObservacion());
                objActualizar.setIdUsuarioModificacion(obj.getIdUsuarioModificacion());

                forestalRepository.actualizarEstadoPermisoForestal(objActualizar);
                break;
            case "SUBSANAR": // Requisitos Observados

                objActualizar = new PermisoForestalEntity();
                objActualizar.setIdPermisoForestal(obj.getIdPermisoForestal());
                objActualizar.setCodigoEstado("EPSFVALOB");
                objActualizar.setObservacion(regSol.getObservacion());
                objActualizar.setIdUsuarioModificacion(obj.getIdUsuarioModificacion());
                //objActualizar.setFechaRequisitoObs(new Date());
                forestalRepository.actualizarEstadoPermisoForestal(objActualizar);

                //enviando notificación
                asuntoMail = "SERFOR::SOLICITUD Nº " + regSol.getIdPermisoForestal() + " OBSERVADA";
                mensajeMail = "La solicitud N° : " + regSol.getIdPermisoForestal() + " ha sido observada";
                //emailService.enviarEmailEstandar(regSol.getInformacionGeneral().getCorreo(), regSol.getInformacionGeneral().get(),asuntoMail, mensajeMail );

                break;
            case "EVALUADOR": // En Evaluación

                objActualizar = new PermisoForestalEntity();
                objActualizar.setIdPermisoForestal(obj.getIdPermisoForestal());
                objActualizar.setCodigoEstado("SPFESTEVAL");
                objActualizar.setObservacion(regSol.getObservacion());
                objActualizar.setIdUsuarioModificacion(obj.getIdUsuarioModificacion());
                //objActualizar.setFechaEvaluacion(new Date());
               // forestalRepository.actualizarEstadoPermisoForestal(objActualizar);

                //enviando notificación
                asuntoMail = "SERFOR::SOLICITUD Nº " + regSol.getIdPermisoForestal() + " EN EVALUACIÓN";
                mensajeMail = "La solicitud N° : " + regSol.getIdPermisoForestal() + " esta en evaluación";
                //emailService.enviarEmailEstandar(regSol.getSolicitante().getCorreo(), regSol.getSolicitante().getRazonSocialEmpresa(),asuntoMail, mensajeMail );

                break;

            case "EVALUACIONOBS": // solicitud observada

                objActualizar = new PermisoForestalEntity();
                objActualizar.setIdPermisoForestal(obj.getIdPermisoForestal());
                objActualizar.setCodigoEstado("SPFESTSOLO");
                objActualizar.setIdUsuarioModificacion(obj.getIdUsuarioModificacion());
                //forestalRepository.actualizarEstadoPermisoForestal(objActualizar);

                //enviando notificación
                asuntoMail = "SERFOR::SOLICITUD Nº " + regSol.getIdPermisoForestal() + " OBSERVADA";
                mensajeMail = "La solicitud N° : " + regSol.getIdPermisoForestal() + " ha sido observada.";
                mensajeMail += "<p>Motivo: " + obj.getObservacion() + "</p>";
                //emailService.enviarEmailEstandar(regSol.getSolicitante().getCorreo(), regSol.getSolicitante().getRazonSocialEmpresa(),asuntoMail, mensajeMail );

                break;

            case "APROBARSPF": // solicitud aprobada

                objActualizar = new PermisoForestalEntity();
                objActualizar.setIdPermisoForestal(obj.getIdPermisoForestal());
                objActualizar.setCodigoEstado("EPSFAPRO");
                objActualizar.setIdUsuarioModificacion(obj.getIdUsuarioModificacion());
                forestalRepository.actualizarEstadoPermisoForestal(objActualizar);

                //enviando notificación
                asuntoMail = "SERFOR::SOLICITUD Nº " + regSol.getIdPermisoForestal() + " APROBADA";
                mensajeMail = "La solicitud N° : " + regSol.getIdPermisoForestal() + " ha sido aprobada.";
                //emailService.enviarEmailEstandar(regSol.getSolicitante().getCorreo(), regSol.getSolicitante().getRazonSocialEmpresa(),asuntoMail, mensajeMail );

                break;
            case "DENEGARSPF": // solicitud denegada

                objActualizar = new PermisoForestalEntity();
                objActualizar.setIdPermisoForestal(obj.getIdPermisoForestal());
                objActualizar.setCodigoEstado("SPFESTSOLD");
                objActualizar.setIdUsuarioModificacion(obj.getIdUsuarioModificacion());
                //forestalRepository.actualizarEstadoPermisoForestal(objActualizar);

                //enviando notificación
                asuntoMail = "SERFOR::SOLICITUD Nº " + regSol.getIdPermisoForestal() + " DENEGADA";
                mensajeMail = "La solicitud N° : " + regSol.getIdPermisoForestal() + " ha sido denegada.";
                //emailService.enviarEmailEstandar(regSol.getSolicitante().getCorreo(), regSol.getSolicitante().getRazonSocialEmpresa(),asuntoMail, mensajeMail );

                break;

        }

        result.setSuccess(true);
        result.setMessage("Se actualizó la solicitud de permiso forestal correctamente.");
        return result;
    }*/
    /*
    @Override
    public  ByteArrayResource declaracionJuradaPermisosForestales(Integer id) throws Exception {
        InformacionGeneralPermisoForestalEntity filtro = new InformacionGeneralPermisoForestalEntity();
        filtro.setCodTipoInfGeneral("PFCR");
        filtro.setIdPermisoForestal(id);

        ResultClassEntity<InformacionGeneralPermisoForestalEntity> data = forestalRepository.listarInformacionGeneral(filtro);
        

        OtorgamientoEntity o = new OtorgamientoEntity();
        o.setIdPermisoForestal(id);
        o.setCodPermiso("PFCR");
        //ResultClassEntity otorgamiento = otorgamientoRepository.listarOtorgamiento(o);

 
        XWPFDocument doc = getDoc("PlantillaPermisosFormato.docx");


        List<InformacionGeneralPermisoForestalEntity> infoGeneral = (List<InformacionGeneralPermisoForestalEntity>) data.getData();
        //List<OtorgamientoEntity> infoOtorgamiento = (List<OtorgamientoEntity>) otorgamiento.getData();

        InformacionGeneralPermisoForestalEntity objectInfoGeneral =  new InformacionGeneralPermisoForestalEntity();
        OtorgamientoEntity objectInfoOtorgamiento =  new OtorgamientoEntity();
        if (infoGeneral!=null && !infoGeneral.isEmpty()) {             
            objectInfoGeneral = infoGeneral.get(0);
        }

        //if (infoOtorgamiento!=null && !infoOtorgamiento.isEmpty()) {
        //    objectInfoOtorgamiento = infoOtorgamiento.get(0);
        //}

        DocUtil.setearInfoPermisosForestales(objectInfoGeneral, objectInfoOtorgamiento, doc);

         

        ByteArrayOutputStream b = new ByteArrayOutputStream();
        doc.write(b);
        doc.close();
        return new ByteArrayResource(b.toByteArray());     
    }*/

    @Override
    public ResultClassEntity eliminarPermisoForestal(PermisoForestalDto item) throws Exception {
        return forestalRepository.eliminarPermisoForestal(item);
    }

    

    
}
