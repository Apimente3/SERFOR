package pe.gob.serfor.mcsniffs.service.impl;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.math.BigDecimal;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.stream.Collectors;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.apache.poi.xwpf.usermodel.XWPFDocument;
import org.json.JSONObject;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;
import org.springframework.web.multipart.MultipartFile;
import pe.gob.serfor.mcsniffs.entity.*;
import pe.gob.serfor.mcsniffs.entity.CoreCentral.UbigeoRequest;
import pe.gob.serfor.mcsniffs.entity.Dto.CondicionMinima.ConsultaInfractorDto;
import pe.gob.serfor.mcsniffs.entity.Dto.CondicionMinima.ConsultarRegenteDto;
import pe.gob.serfor.mcsniffs.entity.Dto.Evaluacion.EvaluacionGeneralDto;
import pe.gob.serfor.mcsniffs.entity.Dto.EvaluacionCampoInfraccion.EvaluacionCampoDto;
import pe.gob.serfor.mcsniffs.entity.Dto.MesaPartes.MesaPartesDetalleDto;
import pe.gob.serfor.mcsniffs.entity.Dto.MesaPartes.MesaPartesDto;
import pe.gob.serfor.mcsniffs.entity.Dto.N313_HU03.InfBasicaAereaDetalleDto;
import pe.gob.serfor.mcsniffs.entity.Dto.PlanManejoEvaluacion.CompiladoPgmfDto;
import pe.gob.serfor.mcsniffs.entity.Dto.PlanManejoEvaluacion.PlanManejoEvaluacionDetalleDto;
import pe.gob.serfor.mcsniffs.entity.Dto.Usuario.UsuarioDto;
import pe.gob.serfor.mcsniffs.entity.Evaluacion.DiasHabilesDto;
import pe.gob.serfor.mcsniffs.entity.Evaluacion.EvaluacionActualizarPlan;
import pe.gob.serfor.mcsniffs.entity.Evaluacion.EvaluacionAprovechamientoDto;
import pe.gob.serfor.mcsniffs.entity.Evaluacion.EvaluacionDetalleAprovechamientoDto;
import pe.gob.serfor.mcsniffs.entity.Evaluacion.EvaluacionDetalleDto;
import pe.gob.serfor.mcsniffs.entity.Evaluacion.EvaluacionDto;
import pe.gob.serfor.mcsniffs.entity.Evaluacion.EvaluacionPermisoForestalDetalleDto;
import pe.gob.serfor.mcsniffs.entity.Evaluacion.EvaluacionPermisoForestalDto;
import pe.gob.serfor.mcsniffs.entity.Evaluacion.EvaluacionResumidoDetalleDto;
import pe.gob.serfor.mcsniffs.entity.Evaluacion.EvaluacionResumidoDto;
import pe.gob.serfor.mcsniffs.entity.Evaluacion.InspeccionDocumentoDto;
import pe.gob.serfor.mcsniffs.entity.Evaluacion.ListarEvaluacionDto;
import pe.gob.serfor.mcsniffs.entity.Parametro.*;
import pe.gob.serfor.mcsniffs.repository.*;
import pe.gob.serfor.mcsniffs.repository.util.Constantes;
import pe.gob.serfor.mcsniffs.service.*;
import pe.gob.serfor.mcsniffs.service.client.FeignPideApi;
import pe.gob.serfor.mcsniffs.service.util.DocUtil;
import pe.gob.serfor.mcsniffs.service.util.DocUtilInformeEvaluacion;
import pe.gob.serfor.mcsniffs.service.util.DocUtilResolucion;
import com.google.gson.Gson;
import com.google.gson.internal.LinkedTreeMap;

@Service("EvaluacionService")
public class EvaluacionServiceImpl implements EvaluacionService {

    private static final Logger log = LogManager.getLogger(EvaluacionServiceImpl.class);
    @Value("${spring.urlMcsniffsCoreCentral}")
    private String urlCoreCentral;
    @Autowired
    private EvaluacionRepository evaluacionRepository;
    @Autowired
    private EvaluacionDetalleRepository evaluacionDetalleRepository;
    @Autowired
    private GenericoService genericoService;
    @Autowired
    private TipoDocumentoRepository tipoDocumentoRepository;
    @Autowired
    NotificacionRepository notificacionRepository;
    @Autowired
    private PlanManejoRepository plan;
    @Autowired 
    private FeignPideApi feignPideApi;
    @Autowired 
    private MesaPartesService  mesa;
    @Autowired 
    private SolicitudOpinionRepository opi;
    @Autowired
    private ArchivoService serArchivo;
    @Autowired
    private ServicioExternoService serExt;


    @Override
    public ResultClassEntity<List<EvaluacionDto>> listarEvaluacion(ListarEvaluacionDto dto) throws Exception {


        EvaluacionDto d = new EvaluacionDto();
        d.setIdPlanManejo(dto.getIdPlanManejo());
        d.setCodigoEvaluacion(dto.getCodigoEvaluacion());

        List<EvaluacionDto> lista = evaluacionRepository.listarEvaluacion(d);
        EvaluacionDetalleDto m = null;
        for (EvaluacionDto element : lista) {
            m = new EvaluacionDetalleDto();
            m.setIdEvaluacion(element.getIdEvaluacion());
            m.setCodigoEvaluacionDet(dto.getCodigoEvaluacionDet());
            m.setCodigoEvaluacionDetSub(dto.getCodigoEvaluacionDetSub());
            m.setCodigoEvaluacionDetPost(dto.getCodigoEvaluacionDetPost());            
            element.setListarEvaluacionDetalle(evaluacionDetalleRepository.listarEvaluacionDetalle(m));
        }

        ResultClassEntity result = new ResultClassEntity();
        result.setData(lista);
        result.setSuccess(true);
        result.setMessage(lista.size()>0?"Información encontrada":"No se encontró información");
        return result;
    }

    @Override
    public ResultClassEntity<List<EvaluacionResumidoDto>> listarEvaluacionResumido(EvaluacionResumidoDto dto) throws Exception {


        EvaluacionResumidoDto d = new EvaluacionResumidoDto();
        d.setIdPlanManejo(dto.getIdPlanManejo());

        List<EvaluacionResumidoDto> lista = evaluacionRepository.listarEvaluacionResumido(d);
        EvaluacionResumidoDto m = null;
        for (EvaluacionResumidoDto element : lista) {
            m = new EvaluacionResumidoDto();
            m.setIdEvaluacion(element.getIdEvaluacion());
            m.setCodigoEvaluacion(dto.getCodigoEvaluacion());
            m.setIdPlanManejo(dto.getIdPlanManejo());
            element.setListarEvaluacionDetalle(evaluacionDetalleRepository.listarEvaluacionDetalleResumido(m));
        }

        ResultClassEntity result = new ResultClassEntity();
        result.setData(lista);
        result.setSuccess(true);
        result.setMessage(lista.size()>0?"Información encontrada":"No se encontró información");
        return result;
    }

    @Override
    public ResultClassEntity<List<EvaluacionPermisoForestalDto>> listarEvaluacionPermisoForestal(EvaluacionPermisoForestalDto dto) throws Exception {


        EvaluacionPermisoForestalDto d = new EvaluacionPermisoForestalDto();
        d.setIdPermisoForestal(dto.getIdPermisoForestal());
        d.setCodigoEvaluacion(dto.getCodigoEvaluacion());
        d.setTipoEvaluacion(dto.getTipoEvaluacion());

        List<EvaluacionPermisoForestalDto> lista = evaluacionRepository.listarEvaluacionPermisoForestal(d);
        EvaluacionPermisoForestalDetalleDto m = null;

        for (EvaluacionPermisoForestalDto element : lista) {
            m = new EvaluacionPermisoForestalDetalleDto();

            m.setIdEvaluacionPermiso(element.getIdEvaluacionPermiso());
            m.setCodigoEvaluacionDet(dto.getCodigoEvaluacionDet());
            m.setCodigoEvaluacionDetSub(dto.getCodigoEvaluacionDetSub());
            m.setCodigoEvaluacionDetPost(dto.getCodigoEvaluacionDetPost());
            element.setListarEvaluacionPermisoDetalle(evaluacionDetalleRepository.listarEvaluacionPermisoForestaDetalle(m));
        }

        ResultClassEntity result = new ResultClassEntity();
        result.setData(lista);
        result.setSuccess(true);
        result.setMessage(lista.size()>0?"Información encontrada de la ":"No se encontró información");
        return result;
    }

    @Override
    public Pageable<List<PlanManejoEntity>> filrarEval(Integer idPlanManejo, Integer idTipoPlan, String dniElaborador,
                                                       String nombreTitular, String codigoEstado, String codigoUnico, String fechaPresentacion, Page p,
                                                       Integer idAutoridadDependencia,String ubigeos, String fechaRecepcion,String token) throws Exception {

        UbigeoRequest request = new UbigeoRequest();
        request.setUbigeo(ubigeos);

        Gson gson = new Gson();
        ResultEntity responseApiExt = serExt.ejecutarServicio(urlCoreCentral+"coreCentral/obtenerUbigeoArffs", gson.toJson(request), token);
        JSONObject json_transform = null;
        json_transform = new JSONObject(responseApiExt.getMessage());
        ubigeos=json_transform.get("data").toString();

        return plan.filtrarEval(idPlanManejo, idTipoPlan, dniElaborador,
                nombreTitular, codigoEstado, codigoUnico, fechaPresentacion, p, idAutoridadDependencia, ubigeos, fechaRecepcion);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public ResultClassEntity eliminarEvaluacion(EvaluacionDto dto) throws Exception{
        ResultClassEntity result = null;
        result = evaluacionRepository.eliminarEvaluacion(dto);

        if (dto.getListarEvaluacionDetalle()!=null) {
            for (EvaluacionDetalleDto element : dto.getListarEvaluacionDetalle()) {            
                element.setIdEvaluacion(dto.getIdEvaluacion());
                element.setIdUsuarioElimina(dto.getIdUsuarioElimina());
                result = evaluacionDetalleRepository.eliminarEvaluacionDetalle(element);
            }
        }
        return  result;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public ResultClassEntity eliminarEvaluacionPermisoForestal(EvaluacionPermisoForestalDto dto) throws Exception{
        ResultClassEntity result = null;
        result = evaluacionRepository.eliminarEvaluacionPermisoForestal(dto);

        if (dto.getListarEvaluacionPermisoDetalle()!=null) {
            for (EvaluacionPermisoForestalDetalleDto element : dto.getListarEvaluacionPermisoDetalle()) {
                element.setIdEvaluacionPermiso(dto.getIdEvaluacionPermiso());
                element.setIdUsuarioElimina(dto.getIdUsuarioElimina());
                result = evaluacionDetalleRepository.eliminarEvaluacionPermisoForestalDetalle(element);
            }
        }
        return  result;
    }

    @Override
    public ResultClassEntity<InspeccionDocumentoDto> listarInspeccionTipoDocumento(TipoDocumentoEntity dto) throws Exception{
        
        ParametroEntity p = new ParametroEntity();
        p.setIdTipoParametro(99);
        List<ParametroEntity> listaParametro = genericoService.ListarPorFiltroParametro(p);
        List<TipoDocumentoEntity> listaDocumento = tipoDocumentoRepository.listaTipoDocumentoFiltro(dto);

        InspeccionDocumentoDto data = new InspeccionDocumentoDto();
        data.setListaParametro(listaParametro);
        data.setListaDocumento(listaDocumento);

        ResultClassEntity<InspeccionDocumentoDto> result = new ResultClassEntity<>();
        result.setData(data);
        result.setSuccess(true);
 
        return  result;
    }

    /**
     * @autor:  Rafael Azaña [31-10-2021]
     * @descripción: {Listado de tabs para la evaluacion}
     * @param: EvaluacionDto
     * @return: ResponseEntity<ResponseVO>
     */


    @Override
    public ResultClassEntity<List<EvaluacionDetalleDto>> listarEvaluacionTab(Integer idPlanManejo, String codigo,String codigoEvaluacionDet, String conforme, String codigoEvaluacionDetSub) throws Exception {

        ResultClassEntity<List<EvaluacionDetalleDto>> result = new ResultClassEntity<>();

        result.setData(evaluacionRepository.listarEvaluacionTab(idPlanManejo,codigo,codigoEvaluacionDet,conforme, codigoEvaluacionDetSub));
        result.setSuccess(true);
        result.setMessage("Lista de la Evaluación");

        return result;
    }

    @Override
    public ResultEntity listarEvaluacionGeneral(EvaluacionGeneralDto request) {

        return evaluacionRepository.listarEvaluacionGeneral(request);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public ResultClassEntity registrarEvaluacion(EvaluacionDto dto) throws Exception {
        ResultClassEntity result = null;
        result = new ResultClassEntity<>();

        ResultClassEntity r = evaluacionRepository.obtenerUltimaEvaluacion(dto.getIdPlanManejo());
       
        dto.setIdEvaluacion(r.getCodigo());
        result = evaluacionRepository.registrarEvaluacion(dto);
        dto = (EvaluacionDto) evaluacionRepository.registrarEvaluacion(dto).getData();
        if (dto.getListarEvaluacionDetalle()!=null) {
            for (EvaluacionDetalleDto element : dto.getListarEvaluacionDetalle()) {
                element.setIdEvaluacion(dto.getIdEvaluacion());
                element.setIdUsuarioRegistro(dto.getIdUsuarioRegistro());
                result = evaluacionDetalleRepository.registrarEvaluacionDetalle(element);
            }
        }
        result.setData(dto);
        return  result;
    }

    //PermisoForestal
    @Override
    @Transactional(rollbackFor = Exception.class)
    public ResultClassEntity registrarEvaluacionPermisoForestal(EvaluacionPermisoForestalDto dto) throws Exception {
        ResultClassEntity result = null;
        result = new ResultClassEntity<>();

        ResultClassEntity r = evaluacionRepository.obtenerUltimaEvaluacionPermisoForestal(dto.getIdPermisoForestal());

        dto.setIdEvaluacionPermiso(r.getCodigo());
            String tipo="";
        result = evaluacionRepository.registrarEvaluacionPermisoForestal(dto);
        tipo=result.getMessage();
        if (dto.getListarEvaluacionPermisoDetalle()!=null) {
            for (EvaluacionPermisoForestalDetalleDto element : dto.getListarEvaluacionPermisoDetalle()) {
                element.setIdEvaluacionPermiso(dto.getIdEvaluacionPermiso());
                element.setIdUsuarioRegistro(dto.getIdUsuarioRegistro());
                result = evaluacionDetalleRepository.registrarEvaluacionPermisoForestalDetalle(element);
            }
        }
        if(tipo.equals("EEVPF")){tipo="Evaluación";}else if(tipo.equals("EVPF")){tipo="Validación";}
        result.setMessage("Se registró la "+tipo + " correctamente.");
        result.setData(dto);
        return  result;
    }

    @Override
    public ResultEntity<PlanManejoEvaluacionDetalleDto> listarEvaluacionDetalle(Integer idPlanManejoEval) {
        // TODO Auto-generated method stub
        return null;
    }

    /**
     * @autor: Alexis Salgado - 15-09-2021
     * @modificado:
     * @descripción: {Obtiene un archivo word}
     */
    private XWPFDocument getDoc(String nameFile) throws NullPointerException, IOException {
        InputStream file = getClass().getClassLoader().getResourceAsStream(nameFile);
        return new XWPFDocument(file);
    }

    @Override
    public ResultArchivoEntity generarInformacionEvaluacion(CompiladoPgmfDto compiladoPgmfDto) throws IOException {
        XWPFDocument doc = getDoc("plantillaEvaluacionPOAC.docx");
        XWPFDocument doc2 = getDoc("plantillaEvaluacionPGMFA.docx");
        ResultEntity<FichaEvaluacionEntitty> listarFichaCabera=listarFichaCabera(compiladoPgmfDto.getIdPlanManejo(), compiladoPgmfDto.getCodigoProceso());
        if(compiladoPgmfDto.getCodigoProceso().equals("POAC")){
            DocUtil.setearTitularRegente(listarFichaCabera.getData(),doc,compiladoPgmfDto.getCodigoProceso()); 
            DocUtil.setearTitularRegentePOAC(listarFichaCabera.getData(), doc);
            MesaPartesDto dto = new MesaPartesDto();
            dto.setIdPlanManejo(dto.getIdPlanManejo());
            ResultClassEntity<List<MesaPartesDto>> lstArchivos = null;
            try {
                lstArchivos = mesa.listarMesaPartes(dto);
                DocUtil.setearMesaPartes(lstArchivos.getData(), doc);
                List<SolicitudOpinionEntity> lstOpinion= opi.ListarSolicitudOpinionEvaluacion(compiladoPgmfDto.getIdPlanManejo(), compiladoPgmfDto.getCodigoProceso(),null,null,null,null);
                DocUtil.setearOpiniones(lstOpinion, doc);
            } catch (Exception e) {
                e.printStackTrace();
            }
        }else if(compiladoPgmfDto.getCodigoProceso().equals("PGMFA")){
            DocUtil.setearTitularRegente(listarFichaCabera.getData(),doc2,compiladoPgmfDto.getCodigoProceso()); 
            DocUtil.setearTitularRegentePGFMA(listarFichaCabera.getData(),doc2);
            MesaPartesDto dto = new MesaPartesDto();
            dto.setIdPlanManejo(dto.getIdPlanManejo());
            ResultClassEntity<List<MesaPartesDto>> lstArchivos = null;
            try {
                lstArchivos = mesa.listarMesaPartes(dto);
                DocUtil.setearMesaPartes(lstArchivos.getData(), doc2);
                List<SolicitudOpinionEntity> lstOpinion= opi.ListarSolicitudOpinionEvaluacion(compiladoPgmfDto.getIdPlanManejo(), compiladoPgmfDto.getCodigoProceso(),null,null,null,null);
                DocUtil.setearOpiniones(lstOpinion, doc2);
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
        ByteArrayOutputStream b = new ByteArrayOutputStream();
        if(compiladoPgmfDto.getCodigoProceso().equals("POAC")){
            doc.write(b);
            doc.close();
        }else if(compiladoPgmfDto.getCodigoProceso().equals("PGMFA")){
            doc2.write(b);
            doc2.close();
        }
        
        
        ResultArchivoEntity word = new ResultArchivoEntity();
        word.setNombeArchivo("InformeEvaluacion.docx");
        word.setTipoDocumento("COMPILADO");
        word.setArchivo(b.toByteArray());
        return word;
    }

    public ResultClassEntity obtenerRegente(String numeroDocumento, String token) throws Exception {
       
        ConsultaInfractorDto dto = new ConsultaInfractorDto();
        ConsultarRegenteDto consulregente = feignPideApi.consultarRegente(token, dto);
        ConsultarRegenteDto.Regente regente = new ConsultarRegenteDto.Regente();

        if (consulregente!=null && consulregente.getDataService() != null){
            for (ConsultarRegenteDto.Regente i : consulregente.getDataService()) {
                if (i.getNumeroDocumento()!=null && i.getNumeroDocumento().equals(numeroDocumento)){
                    regente.setId(i.getId());
                    regente.setApellidos(i.getApellidos());
                    regente.setPeriodo(i.getPeriodo());
                    regente.setNumeroLicencia(i.getNumeroLicencia());
                    regente.setEstado(i.getEstado());
                    regente.setNumeroDocumento(i.getNumeroDocumento());
                    break;
                }
            }
        }
        
        ResultClassEntity result = new ResultClassEntity();
        result.setSuccess(true);
        result.setData(regente);

        return result;
    }




    @Override
    public ResultEntity<FichaEvaluacionEntitty> listarFichaCabera(Integer idPlanManejo, String codigoProceso) {
        return evaluacionRepository.listarFichaCabera(idPlanManejo,codigoProceso);
    }

    

    @Override
    public ResultClassEntity diasHabiles(DiasHabilesDto dto) throws Exception {
        ResultClassEntity result = new ResultClassEntity<>();
        result = evaluacionRepository.diasHabiles(dto);
        result.setSuccess(true);
        result.setMessage("Días Hábiles");
        result.setData(dto);

        return result;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public ResultClassEntity evaluacionActualizarPlan(EvaluacionActualizarPlan dto) throws Exception{
        ResultClassEntity result = null;
        result = evaluacionRepository.evaluacionActualizarPlan(dto);

       
        return  result;
    }
    /*
    @Override
    public ResultClassEntity evaluacionActualizarPlanManejo(PlanManejoDto dto) throws Exception{
        ResultClassEntity result = null;

        result = plan.actualizarPlanManejoEstado(dto);

        if(result.getSuccess()){

            TituloHabilitantePersonaInput titular = new TituloHabilitantePersonaInput();
            titular.setIdPlanManejo(dto.getIdPlanManejo());
            ResultClassEntity response =  tituloHabilitantePersonaRepository.listarTituloHabilitantePersona(titular);
            List<TituloHabilitantePersona> lista = new ArrayList<>();
            if(response.getData()!=null){
                lista = (List<TituloHabilitantePersona>) response.getData();
            }
            String numeroDocumento="";
            String titularName="";
            String correo="",correoRepresentante="",correoRegente="";
            String nombre="",paterno="", materno="";
            if(!lista.isEmpty()) {
                for (TituloHabilitantePersona persona : lista) {
                    if(persona.getCodigo().equals("PERTIRETIT")){
                        numeroDocumento = persona.getNumeroDocumento();
                        correo = persona.getEmail();
                        if(persona.getTipoPersona().equals("TPERNATU")){
                            nombre= persona.getNombres()!=null?persona.getNombres():"";
                            paterno= persona.getApellidoPaterno()!=null?persona.getApellidoPaterno():"";
                            materno= persona.getApellidoMaterno()!=null?persona.getApellidoMaterno():"";
                            titularName = nombre+" "+paterno+" "+materno;
                        }else{
                            titularName= persona.getRazonSocial()!=null?persona.getRazonSocial():"";
                        }
                    }else if(persona.getCodigo().equals("PERTIRERLE")){
                        correoRepresentante = persona.getEmail();
                    }else if(persona.getCodigo().equals("PERTIREREG")){
                        correoRegente = persona.getEmail();
                    }
                }
            }
            dto.setEmailRegente(dto.getEmailRegente()!=null?dto.getEmailRegente():"");
            if ( dto.getCodigoEstado().equals("EPLMOBSM")) {
                enviarCorreoMesaPartes(numeroDocumento,dto,titularName,correoRepresentante,dto.getEmailRegente());
            }else if ( dto.getCodigoEstado().equals("EPLMOBSG")) {
                enviarCorreoEvaluacion(numeroDocumento,dto,correo,titularName,correoRepresentante,dto.getEmailRegente());
            }else if ( dto.getCodigoEstado().equals("EPLMPRES")) {
                enviarCorreo(dto.getIdPlanManejo(),correo,correoRepresentante,dto.getEmailRegente());
            }
            else if ( dto.getCodigoEstado().equals("EPLMEEVAL")) {

                Gson gson = new Gson();
                String token= ((ServletRequestAttributes) RequestContextHolder.getRequestAttributes()).getRequest().getHeader("Authorization");

                UsuarioDto user= new UsuarioDto();
                user.setUbigeos(dto.getUbigeos());
                user.setCodigoPerfil(dto.getCodigoPerfil());
                user.setCodigoAplicacion(dto.getCodigoAplicacion());
                ResultEntity responseApiExt = serExt.ejecutarServicio(urlSeguridad+"usuario/listarUsuarioPorPerfil", gson.toJson(user), token);

                if(responseApiExt.getIsSuccess()){

                    ResultEntity resultApiExt = gson.fromJson( responseApiExt.getMessage(), ResultEntity.class);
                    String[] mails = new String[resultApiExt.getData().size()];
                    int cont = 0;
                    for(Object item: resultApiExt.getData().stream().toArray()){
                        LinkedTreeMap<Object,Object> val = (LinkedTreeMap) item;
                        mails[cont]=val.get("correoElectronico").toString();
                        cont++;
                    }
                    EmailEntity email = new EmailEntity();

                    email.setSubject("Plan General de Manejo Forestal  a AUTIRIDADES FORESTALES");
                    email.setEmail(mails);

                    String body="<html><head>"
                            +"<meta http-equiv=Content-Type content='text/html; charset=windows-1252'>"
                            +"<meta name=Generator content='Microsoft Word 15 (filtered)'>"
                            +"</head>"
                            +"<body lang=ES-PE style='word-wrap:break-word'>"
                            +"<div class=WordSection1>"
                            +"<p class=MsoNormal><span lang=ES>Estimado(a)s:</span>"+"AUTIRIDADES FORESTALES"+" </p>"
                            +"<br>"
                            +"<p class=MsoNormal><span lang=ES>  Se le informa que el Plan de Manejo "+   dto.getIdPlanManejo()+" Se envio para Realizar La evaluación </span></p>"
                            +"<p class=MsoNormal><span lang=ES>  Recordarle que tiene que registrar la Inspeccion Ocular, deberán ser presentadas conforme al plazo establecido por ley (10 días hábiles)</span></p>"
                            +"<br><br><br>"
                            +"<p class=MsoNormal><b><i><span lang=ES>Atte. MCSniffs</span></i></b><i></i></p>"
                            +"</div></body></html>";
                    email.setContent(body);

                    emailService.sendEmail(email);


                }


            }
        }



        return  result;
    }*/

    public void registrarNotificacion(NotificacionEntity param) throws Exception {
        ResultClassEntity resultNotificacion = notificacionRepository.registrarNotificacion(param);
    }

    /*
    public void enviarCorreoEvaluacion( String numeroDocumento, PlanManejoDto plan,String correo, String titularName, String correoRepresentante,String correoRegente) throws Exception{

        PlanManejoEntity planManejoEntity = new PlanManejoEntity();
        PlanManejoDto planManejoDto = new PlanManejoDto();
        planManejoDto.setIdPlanManejo(plan.getIdPlanManejo());

        ResultClassEntity planManejo= planManejoService.ObtenerPlanManejo(planManejoDto);
        if(planManejo.getData()!=null){
            planManejoEntity = (PlanManejoEntity) planManejo.getData();
        }

        List<EvaluacionResultadoDetalleDto> lista = new ArrayList<>();
        ResultClassEntity result = service.ListarEvaluacionResultado(plan.getIdPlanManejo(),planManejoEntity.getDescripcion(),planManejoEntity.getDescripcion()+"REEVGI");
        if(result.getData()!=null){
            lista = (List<EvaluacionResultadoDetalleDto>) result.getData();
        }
        String observacion="";
        if(!lista.isEmpty()){
            EvaluacionResultadoDetalleDto dto = lista.stream().findFirst().get();
            observacion = dto.getAsunto();
        }

        String[] e ;
        if(!correoRepresentante.isEmpty() && !correoRegente.isEmpty()){
            e = new String[]{correo, correoRepresentante, correoRegente};
        }else if(!correoRepresentante.isEmpty() && correoRegente.isEmpty()){
            e = new String[]{correo, correoRepresentante};
        }else if(correoRepresentante.isEmpty() && !correoRegente.isEmpty()){
            e = new String[]{correo, correoRegente};
        }else{
            e = new String[]{correo};
        }
                //String[] e = {"rafael.stiven.azana.gil@gmail.com"};

        EmailEntity email = new EmailEntity();
        String patch="";
        if(planManejoEntity.getDescripcion().equals(Constantes.PLAN_TYPE_POCC)){
             email.setSubject("Plan Operativo observado por Evaluador ARFFS");
            patch = "/planificacion/plan-operativo-concesiones-maderables/"+plan.getIdPlanManejo();
        }else if(planManejoEntity.getDescripcion().equals(Constantes.PLAN_TYPE_PGMF)) {
             email.setSubject("Plan General de Manejo Forestal observado por Evaluador ARFFS");
            patch = "/planificacion/concesion-forestal-maderables/"+plan.getIdPlanManejo();
        }else if(planManejoEntity.getDescripcion().equals(Constantes.PLAN_TYPE_PGMFA)) {
            email.setSubject("Plan General de Manejo Forestal observado por Evaluador ARFFS");
            patch = "/planificacion/plan-general-manejo/"+plan.getIdPlanManejo();
        }else if(planManejoEntity.getDescripcion().equals(Constantes.PLAN_TYPE_DEMA)) {
            email.setSubject("Plan DEMA observado por Evaluador ARFFS");
            patch = "/planificacion/evaluacion-consideraciones-dema/"+plan.getIdPlanManejo();
        }

        email.setEmail(e);
        String body="<html><head>"
                +"<meta http-equiv=Content-Type content='text/html; charset=windows-1252'>"
                +"<meta name=Generator content='Microsoft Word 15 (filtered)'>"
                +"</head>"
                +"<body lang=ES-PE style='word-wrap:break-word'>"
                +"<div class=WordSection1>"
                +"<p class=MsoNormal><span lang=ES>Estimado(a):</span>"+titularName+" </p>"
                +"<br>"
                +"<p class=MsoNormal><span lang=ES>  Se le informa que el Plan de Manejo "+   plan.getIdPlanManejo()+" fue observado por el evaluador ARFFS </span></p>"
                +"<p class=MsoNormal><span lang=ES>  Recordarle que la subsanación de la(s) observación(es) al "+planManejoEntity.getDescripcion()+", deberán ser presentadas conforme al plazo establecido por ley (10 días hábiles)</span></p>"
                +"<br><br><br>"
                +"<p class=MsoNormal><b><i><span lang=ES>Atte. MCSniffs</span></i></b><i></i></p>"
                +"</div></body></html>";
        email.setContent(body);

        emailService.sendEmail(email);

        NotificacionEntity param = new NotificacionEntity();
        param.setIdNotificacion(0);
        param.setCodigoDocgestion(plan.getCodigoEstado());
        param.setNumDocgestion(plan.getIdPlanManejo());
        param.setMensaje("El plan de manejo "+plan.getIdPlanManejo()+" ha sido observado por el evaluador ARFFS");
        param.setCodigoPerfil("ADM000002");
        param.setFechaInicio(new Timestamp(System.currentTimeMillis()));
        param.setCantidadDias(10);
        param.setUrl(patch);
        param.setIdUsuarioRegistro(plan.getIdUsuarioRegistro());
        param.setNumeroDocumentoTitular(numeroDocumento);
        param.setObservacion(observacion);
        registrarNotificacion(param);

    }*/
    /*
    public void enviarCorreoMesaPartes(String numeroDocumento, PlanManejoDto plan,String titularName, String correoRepresentante,String correoRegente) throws Exception{

        ResultClassEntity response = mesaPartesService.listarMesaParte(null,plan.getIdPlanManejo());
        List<MesaPartesDto> lista = new ArrayList<>();
        if(response.getData()!=null){
            lista = (List<MesaPartesDto>) response.getData();
        }

        if(!lista.isEmpty()){
            for (MesaPartesDto mesaPartesDto : lista) {
                String[] e;
                if(!correoRepresentante.isEmpty() && !correoRegente.isEmpty()){
                     e = new String[]{mesaPartesDto.getCorreo(), correoRepresentante, correoRegente};
                }else if(!correoRepresentante.isEmpty() && correoRegente.isEmpty()){
                    e = new String[]{mesaPartesDto.getCorreo(), correoRepresentante};
                }else if(correoRepresentante.isEmpty() && !correoRegente.isEmpty()){
                    e = new String[]{mesaPartesDto.getCorreo(), correoRegente};
                }else{
                    e = new String[]{mesaPartesDto.getCorreo()};
                }
               //String[] e = {mesaPartesDto.getCorreo(),correoRepresentante,correoRegente};
                //String[] e = {"rafael.stiven.azana.gil@gmail.com"};

                EmailEntity email = new EmailEntity();
                String patch="";
                if(mesaPartesDto.getTipoPlan().equals(Constantes.PLAN_TYPE_POCC)){
                    email.setSubject("Plan Operativo observado por Mesa de Partes");
                    patch = "/planificacion/plan-operativo-concesiones-maderables/"+plan.getIdPlanManejo();
                }else if(mesaPartesDto.getTipoPlan().equals(Constantes.PLAN_TYPE_PGMF)) {
                    email.setSubject("Plan General de Manejo Forestal observado por Mesa de Partes");
                    patch = "/planificacion/concesion-forestal-maderables/"+plan.getIdPlanManejo();
                }else if(mesaPartesDto.getTipoPlan().equals(Constantes.PLAN_TYPE_PGMFA)) {
                    email.setSubject("Plan General de Manejo de CCNN observado por Mesa de Partes");
                    patch = "/planificacion/consideraciones-pgmfa/"+plan.getIdPlanManejo();
                }else if(mesaPartesDto.getTipoPlan().equals(Constantes.PLAN_TYPE_DEMA)) {
                    email.setSubject("Plan DEMA observado por Mesa de Partes");
                    patch = "/planificacion/generar-declaracion-manejo-dema/"+plan.getIdPlanManejo();
                }else if(mesaPartesDto.getTipoPlan().equals(Constantes.PLAN_TYPE_DEMAC)) {
                    email.setSubject("Plan DEMA observado por Mesa de Partes");
                    patch = "/planificacion/generar-declaracion-dema-predios/"+plan.getIdPlanManejo();
                }else if(mesaPartesDto.getTipoPlan().equals(Constantes.PLAN_TYPE_PMFIP)) {
                    email.setSubject("Plan PMFI observado por Mesa de Partes");
                    patch = "/planificacion/plan-manejo-intermedio-predios/"+plan.getIdPlanManejo();
                }



                email.setEmail(e);
                String body="<html><head>"
                        +"<meta http-equiv=Content-Type content='text/html; charset=windows-1252'>"
                        +"<meta name=Generator content='Microsoft Word 15 (filtered)'>"
                        +"</head>"
                        +"<body lang=ES-PE style='word-wrap:break-word'>"
                        +"<div class=WordSection1>"
                        +"<p class=MsoNormal><span lang=ES>Estimado(a):</span>"+titularName+" </p>"
                        +"<br>";

                if(mesaPartesDto != null && mesaPartesDto.getListarMesaPartesDetalle() != null && mesaPartesDto.getListarMesaPartesDetalle().size()>0){
                    body+="<ul>";
                    for(MesaPartesDetalleDto detalle: mesaPartesDto.getListarMesaPartesDetalle()){
                        if(detalle != null && detalle.getConforme() != null && detalle.getConforme()==false){
                            body += " <li>"+detalle.getNombreDocumento()+" con <b>Observación: </b>"+detalle.getObservacion()+"</li>";
                        }
                    }
                    body+="</ul><br>";
                }

                body+="<p class=MsoNormal><span lang=ES>Observaciones / Requisitos Faltantes: "+   (mesaPartesDto.getMaximoObs())+" </span></p> <br>";


                body+="<p class=MsoNormal><span lang=ES>  Se le informa que el Plan de Manejo "+   (mesaPartesDto.getIdPlanManejo().toString())+" fue observado por Mesa de Partes </span></p>"
                        +"<p class=MsoNormal><span lang=ES>  Recordarle que la subsanación de la(s) observación(es) a los requisitos del "+mesaPartesDto.getTipoPlan()+", deberán ser presentadas conforme al plazo establecido por Ley 27444. Art. 136° Observaciones a documentación presentada: Subsanar las observaciones dentro de un plazo máximo de dos días hábiles.</span></p>"
                        +"<br><br><br>"
                        +"<p class=MsoNormal><b><i><span lang=ES>Atte. MCSniffs</span></i></b><i></i></p>"
                        +"</div></body></html>";
                email.setContent(body);

                emailService.sendEmail(email);
                NotificacionEntity param = new NotificacionEntity();
                param.setIdNotificacion(0);
                param.setCodigoDocgestion(plan.getCodigoEstado());
                param.setNumDocgestion(plan.getIdPlanManejo());
                param.setMensaje("El plan de manejo "+plan.getIdPlanManejo()+" ha sido observado en mesa de partes");
                param.setCodigoPerfil("ADM000002");
                param.setFechaInicio(new Timestamp(System.currentTimeMillis()));
                param.setCantidadDias(2);
                param.setUrl(patch);
                param.setIdUsuarioRegistro(plan.getIdUsuarioRegistro());
                param.setNumeroDocumentoTitular(numeroDocumento);
                param.setObservacion(mesaPartesDto.getMaximoObs());
                registrarNotificacion(param);
            }
        }
    }*/
    /*
    public void enviarCorreo(Integer idPlanManejo,String correo, String correoRepresentante,String correoRegente) throws Exception{

        TituloHabilitantePersonaInput titular = new TituloHabilitantePersonaInput();
        titular.setIdPlanManejo(idPlanManejo);
        ResultClassEntity response =  tituloHabilitantePersonaRepository.listarTituloHabilitantePersona(titular);
        List<TituloHabilitantePersona> lista = new ArrayList<>();
        if(response.getData()!=null){
            lista = (List<TituloHabilitantePersona>) response.getData();
        }

        if(!lista.isEmpty()){
            for (TituloHabilitantePersona persona : lista) {
                String[] e ;
                if(!correoRepresentante.isEmpty() && !correoRegente.isEmpty()){
                    e = new String[]{correo, correoRepresentante, correoRegente};
                }else if(!correoRepresentante.isEmpty() && correoRegente.isEmpty()){
                    e = new String[]{correo, correoRepresentante};
                }else if(correoRepresentante.isEmpty() && !correoRegente.isEmpty()){
                    e = new String[]{correo, correoRegente};
                }else{
                    e = new String[]{correo};
                }
                //String[] e = {"rafael.stiven.azana.gil@gmail.com"};
                String titularName="";
                String nombre="",paterno="", materno="";
                if(persona.getTipoPersona().equals("TPERNATU")){
                    nombre= persona.getNombres()!=null?persona.getNombres():"";
                    paterno= persona.getApellidoPaterno()!=null?persona.getApellidoPaterno():"";
                    materno= persona.getApellidoMaterno()!=null?persona.getApellidoMaterno():"";
                    titularName = nombre+" "+paterno+" "+materno;
                }else{
                    titularName= persona.getRazonSocial()!=null?persona.getRazonSocial():"";
                }
                EmailEntity email = new EmailEntity();

                email.setSubject("Plan General de Manejo Forestal presentado a Mesa de Partes");
                email.setEmail(e);
                String body="<html><head>"
                        +"<meta http-equiv=Content-Type content='text/html; charset=windows-1252'>"
                        +"<meta name=Generator content='Microsoft Word 15 (filtered)'>"
                        +"</head>"
                        +"<body lang=ES-PE style='word-wrap:break-word'>"
                        +"<div class=WordSection1>"
                        +"<p class=MsoNormal><span lang=ES>Estimado(a):</span>"+titularName+" </p>"
                        +"<br>"
                        +"<p class=MsoNormal><span lang=ES>  Se le informa que el Plan de Manejo "+   idPlanManejo+" fue enviado a Mesa de Partes con éxito. </span></p>"
                        +"<p class=MsoNormal><span lang=ES>  Recordarle que si Mesa de Partes realiza alguna observación de los requisitos del PGMF presentado, estas deberán ser subsanadas conforme al plazo estabblecido por ley</span></p>"
                        +"<br><br><br>"
                        +"<p class=MsoNormal><b><i><span lang=ES>Atte. MCSniffs</span></i></b><i></i></p>"
                        +"</div></body></html>";
                email.setContent(body);

                emailService.sendEmail(email);
            }
        }
    }*/


    /*
    @Override
    public ResultArchivoEntity plantillaResolucion(Integer idPlanManejo,String tipoPlan) throws Exception {

        XWPFDocument doc = getDoc("Plantilla_de_resolucion.docx");
        ListarEvaluacionDto dto= new ListarEvaluacionDto();
        dto.setIdPlanManejo(idPlanManejo);
        //System.out.println("tipoPlan "+tipoPlan);
        //InformacionGeneral
        //InformacionGeneralDEMAEntity o = new InformacionGeneralDEMAEntity();
        //o.setIdPlanManejo(idPlanManejo);
        //o = infoGeneralDemaRepo.listarInformacionGeneralDema(o).getData()!=null?
        //        infoGeneralDemaRepo.listarInformacionGeneralDema(o).getData().size()>0?infoGeneralDemaRepo.listarInformacionGeneralDema(o).getData().get(0):null:null;

        InformacionGeneralDto info = new InformacionGeneralDto();
        InformacionGeneralDtoInput oip = new InformacionGeneralDtoInput();
        oip.setIdPlanManejo(idPlanManejo);
        var listInfo = (List<InformacionGeneralDto>)infoGeneralRepo.listarInformacionGeneral(oip).getData();
        if(listInfo!=null && !listInfo.isEmpty()){
            info = listInfo.get(0);
        }

        DocUtilResolucion.setearInfoResolucion(info,doc);

        //CUADRO 1
        List<InfBasicaAereaDetalleDto>  listaInfBasicaAereaDetalleDto=DocUtilResolucion.listarInfBasicaAereaTipoPlan(informacionBasicaRepository,tipoPlan,idPlanManejo);
        System.out.println("plantillaResolucion C1  idPlanManejo  "+idPlanManejo+"  tipoPlan  "+tipoPlan+" listaInfBasicaAereaDetalleDto  "+listaInfBasicaAereaDetalleDto.size());
       // http://10.6.1.162/mcsniffs-rest/api/informacionBasica/listarInfBasicaAerea?idInfBasica=PMFIC&idPlanManejo=1441&codCabecera=PMFICINFBASUUMF;
        if(listaInfBasicaAereaDetalleDto!=null && listaInfBasicaAereaDetalleDto.size()>=0) DocUtilResolucion.procesarCuadro1(listaInfBasicaAereaDetalleDto,doc);
        //CUADRO 2
        List<Anexo2Dto>  listaAnexo2Dto=censoForestalRepository.ResultadosPOConcesionesAnexos2( idPlanManejo,  tipoPlan, 3,null);
        if(listaAnexo2Dto!=null && listaAnexo2Dto.size()>=0) DocUtilResolucion.procesarCuadro2(o.getAreaTotal(),listaAnexo2Dto,doc);
        //CUADRO 3
        List<InfBasicaAereaDetalleDto>  listaInfBasicaAerea=DocUtilResolucion.listarInfBasicaAereaTipoPlan(informacionBasicaRepository,tipoPlan,idPlanManejo);
        System.out.println("plantillaResolucion C3  idPlanManejo  "+idPlanManejo+"  tipoPlan  "+tipoPlan+" listaInfBasicaAerea  "+listaInfBasicaAerea.size());
        if(listaInfBasicaAerea!=null && listaInfBasicaAerea.size()>=0) DocUtilResolucion.procesarCuadro3(listaInfBasicaAerea,doc);
        //CUADRO 4
        if(listaAnexo2Dto!=null && listaAnexo2Dto.size()>=0) DocUtilResolucion.procesarCuadro4(o.getAreaTotal(),listaAnexo2Dto,doc);
        //CUADRO 5
        CronogramaActividadEntity request=new CronogramaActividadEntity();
        request.setCodigoProceso( tipoPlan);
        request.setIdPlanManejo(idPlanManejo);
        ResultEntity<CronogramaActividadEntity>  listaCronogramaActividadEntity=CronogramaActividesRepository.listarCronogramaActividad( request);
        if(listaCronogramaActividadEntity.getData()!=null && listaCronogramaActividadEntity.getData().size()>=0) DocUtilResolucion.procesarCuadro5(listaCronogramaActividadEntity.getData(),doc);

        ByteArrayOutputStream b = new ByteArrayOutputStream();
        doc.write(b);
        doc.close();

        ResultArchivoEntity word = new ResultArchivoEntity();
        word.setNombeArchivo("Plantilla_de_resolucion.docx");
        word.setTipoDocumento("Resolucion");
        word.setArchivo(b.toByteArray());

        return word;
    }*/


    /**
     * @autor: Jason Retamozo 22-03-2022
     * @modificado:
     * @descripción: {Obtener Archivo Plantilla Informe}
     * @param: Integer idPlanManejo
     */
    /*
    @Override
    public ByteArrayResource plantillaInformeEvaluacion(Integer idPlanManejo,String tipoProceso) throws Exception{
        XWPFDocument doc = getDoc("plantillaInformeEvaluacion.docx");

        //titulo
        InformacionGeneralDEMAEntity o = new InformacionGeneralDEMAEntity();
        o.setIdPlanManejo(idPlanManejo);
        o.setCodigoProceso(tipoProceso);
        ResultEntity<InformacionGeneralDEMAEntity> info=infoGeneralDemaRepo.listarInformacionGeneralDema(o);
        //2. objetivos
        ObjetivoManejoEntity objetivo = new ObjetivoManejoEntity();
        objetivo.setCodigoObjetivo(tipoProceso);
        objetivo.setIdPlanManejo(idPlanManejo);
        ResultEntity<ObjetivoManejoEntity> lstObjetivos= objetivoservice.listarObjetivoManejo(objetivo);
        if(info.getData()!=null && info.getData().size()>0){
            System.out.println("titulo  "+info.getData().size());
            o=info.getData().get(0);
            DocUtilInformeEvaluacion.processFile(o,lstObjetivos.getData(),doc);
        }
        //4. resultados obtenidos
        // Resultados de solicitud opinion
        List<SolicitudOpinionEntity> ListarSolicitudOpinion =  solicitudOpinionRepository.ListarSolicitudOpinionEvaluacion(idPlanManejo, tipoProceso,  null,null,null,null);
        if(ListarSolicitudOpinion!=null && ListarSolicitudOpinion.size()>=0) DocUtilInformeEvaluacion.procesarResultadoEvaluacion1(0,ListarSolicitudOpinion,doc);

        // Resultados de Inspeccion ocular
        EvaluacionCampoDto p = new EvaluacionCampoDto();
        p.setApellidoTitular(""); //
        p.setDocumentoGestion(idPlanManejo); //
        p.setIdEvaluacionCampoEstado(0); //
        p.setNumThActoAdmin(""); //
        p.setPageNum(1);//
        p.setPageSize(10);//
        p.setTipoDocumentoGestion("");//
        p.setTitular(""); //
        ResultClassEntity listarEvaluacionCampo =evaluacionCampoRespository.listarEvaluacionCampo(p);
        List<EvaluacionCampoDto> listaOcular = new ArrayList<EvaluacionCampoDto>();
        if(listarEvaluacionCampo.getData()!=null) {
            listaOcular=(List<EvaluacionCampoDto>) listarEvaluacionCampo.getData();
            if(listaOcular!=null && listaOcular.size()>=0) DocUtilInformeEvaluacion.procesarResultadoEvaluacion2(1,listaOcular,doc);
        }

        // Resultados de Observacion
            EvaluacionResumidoDto d = new EvaluacionResumidoDto();
            d.setIdPlanManejo(idPlanManejo);

            List<EvaluacionResumidoDto> lista = evaluacionRepository.listarEvaluacionResumido(d);
            List<EvaluacionResumidoDetalleDto> listaDetalle = new ArrayList<EvaluacionResumidoDetalleDto>();
            EvaluacionResumidoDto m = null;
            for (EvaluacionResumidoDto element : lista) {
                m = new EvaluacionResumidoDto();
                m.setIdEvaluacion(element.getIdEvaluacion());
                element.setListarEvaluacionDetalle(evaluacionDetalleRepository.listarEvaluacionDetalleResumido(m));
                listaDetalle=element.getListarEvaluacionDetalle();
            }
            if(listaDetalle!=null && listaDetalle.size()>=0) DocUtilInformeEvaluacion.procesarResultadoEvaluacion3(2,listaDetalle,doc);



        //CUADRO 1 Coordenadas UTM
        // tabla indice word 0
        List<InfBasicaAereaDetalleDto>  listaInfBasicaAereaDetalleDto=informacionBasicaRepository.listarInfBasicaAerea(tipoProceso,idPlanManejo,"PMFICINFBASUUMF");
        if(listaInfBasicaAereaDetalleDto!=null && listaInfBasicaAereaDetalleDto.size()>=0) DocUtilInformeEvaluacion.procesarCuadro1(3,listaInfBasicaAereaDetalleDto,doc);
        //CUADRO 2  :Especies de la DEMA
        // tabla indice word 1
        List<Anexo2Dto>  listaAnexo2Dto=censoForestalRepository.ResultadosPOConcesionesAnexos2( idPlanManejo,  tipoProceso, 3,null);
        // if(listaAnexo2Dto!=null && listaAnexo2Dto.size()>=0) DocUtilInformeEvaluacion.procesarCuadro2(4,o.getAreaTotal(),listaAnexo2Dto,doc);
        DocUtilInformeEvaluacion.procesarCuadro2(4,o.getAreaTotal(),listaAnexo2Dto,doc);
        //Cuadro 3 : Desplazamientos de los vertices del area de manejo del Plan de Manejo Forestal  Intermedio.Intermedio.
        // tabla indice word 2
        List<String>  listaC3=new ArrayList<>();
        if(listaC3!=null && listaC3.size()>=0) DocUtilInformeEvaluacion.procesarCuadro3(5,listaC3,doc);
        //Cuadro 4:Desplazamiento de los individuos  aprovechables del PMFI.
        // tabla indice word 3
        List<String>  listaC4=new ArrayList<>();
        if(listaC4!=null && listaC4.size()>=0) DocUtilInformeEvaluacion.procesarCuadro4(6,listaC4,doc);
        //Cuadro 5:Desplazamiento de los individuos semilleros del PMFI de la comunidad nativa
        // tabla indice word 4
        List<String>  listaC5=new ArrayList<>();
        if(listaC5!=null && listaC5.size()>=0) DocUtilInformeEvaluacion.procesarCuadro5(7,listaC5,doc);
        //Anexo 5
        // tabla indice word 5
        http://10.6.1.162/mcsniffs-rest/api/censoForestal/POConcesiones/Anexos/Anexo2?idPlanDeManejo=1441&tipoPlan=PMFIC
         listaAnexo2Dto=censoForestalRepository.ResultadosPOConcesionesAnexos2( idPlanManejo,  tipoProceso, 1,null);
        if(listaAnexo2Dto!=null && listaAnexo2Dto.size()>=0) DocUtilInformeEvaluacion.procesarAnexo5(8,listaAnexo2Dto,doc);
        //Anexo 7
        // tabla indice word 6
        http://10.6.1.162/mcsniffs-rest/api/censoForestal/POConcesiones/Anexos/Anexo2?idPlanDeManejo=1441&tipoPlan=PMFIC
        listaAnexo2Dto=censoForestalRepository.ResultadosAnexo7NoMaderable( idPlanManejo,  tipoProceso);
        if(listaAnexo2Dto!=null && listaAnexo2Dto.size()>=0) DocUtilInformeEvaluacion.procesarAnexo7(9,listaAnexo2Dto,doc);
        //Anexo 8
        // tabla indice word 7
        List<ListaEspecieDto>  listaEspecieDto=censoForestalRepository.ListaEspeciesInventariadasMaderables( idPlanManejo,  tipoProceso);
        if(listaEspecieDto!=null && listaEspecieDto.size()>=0) DocUtilInformeEvaluacion.procesarAnexo8(10,listaEspecieDto,doc);

        ByteArrayOutputStream b = new ByteArrayOutputStream();
        doc.write(b);
        doc.close();
        return new ByteArrayResource(b.toByteArray());
    }*/



    /*
    @Override
    public ByteArrayResource plantillaInformeEvaluacion2(Integer idPlanManejo,String tipoProceso) throws Exception{
        XWPFDocument doc = getDoc("plantillaInformeEvaluacion2.docx");

        String tipoProceso2 = tipoProceso.equals("PGMFA") ? "PGMF" : tipoProceso;
        //titulo
        //InformacionGeneralDEMAEntity o = new InformacionGeneralDEMAEntity();
        //o.setIdPlanManejo(idPlanManejo);
        //o.setCodigoProceso(tipoProceso);
        //ResultEntity<InformacionGeneralDEMAEntity> info=infoGeneralDemaRepo.listarInformacionGeneralDema(o);

        InformacionGeneralDto info = new InformacionGeneralDto();
        InformacionGeneralDtoInput oip = new InformacionGeneralDtoInput();
        oip.setIdPlanManejo(idPlanManejo);
        var listInfo = (List<InformacionGeneralDto>)infoGeneralRepo.listarInformacionGeneral(oip).getData();
        if(listInfo!=null && !listInfo.isEmpty()){
            info = listInfo.get(0);
        }

        //2. objetivos
        ObjetivoManejoEntity objetivo = new ObjetivoManejoEntity();
        objetivo.setCodigoObjetivo(tipoProceso);
        objetivo.setIdPlanManejo(idPlanManejo);
        ResultEntity<ObjetivoManejoEntity> lstObjetivos= objetivoservice.listarObjetivoManejo(objetivo);
        //if(info.getData()!=null && info.getData().size()>0){
         //   System.out.println("titulo  "+info.getData().size());
         //   o=info.getData().get(0);
            DocUtilInformeEvaluacion.processFile(info,lstObjetivos.getData(),doc);
        //}

        RequisitoEvaluacionEntity reqFiltro = new RequisitoEvaluacionEntity();
        reqFiltro.setIdPlanManejo(idPlanManejo);
        reqFiltro.setCodigoRequisito(tipoProceso2);
        //ResultEntity<RequisitoEvaluacionEntity> requisito = requisitoEvaluacionRepository.listarRequisito(reqFiltro);
        //List<RequisitoEvaluacionEntity> req = new ArrayList<>();
        //if (requisito.getData()!=null && !requisito.getData().isEmpty() && requisito.getData().get(0)!=null) {
        //    req = requisito.getData();
        //}
        //DocUtilInformeEvaluacion.procesarResultadoRequisito(0,req,doc);

        //4. resultados obtenidos
        // Resultados de solicitud opinion
        List<SolicitudOpinionEntity> ListarSolicitudOpinion =  solicitudOpinionRepository.ListarSolicitudOpinionEvaluacion(idPlanManejo, tipoProceso,  null,null,null,null);
        if(ListarSolicitudOpinion!=null && ListarSolicitudOpinion.size()>=0) DocUtilInformeEvaluacion.procesarResultadoEvaluacion1(1,ListarSolicitudOpinion,doc);

        // Resultados de Inspeccion ocular
        EvaluacionCampoDto p = new EvaluacionCampoDto();
        p.setApellidoTitular(""); //
        p.setDocumentoGestion(idPlanManejo); //
        p.setIdEvaluacionCampoEstado(0); //
        p.setNumThActoAdmin(""); //
        p.setPageNum(1);//
        p.setPageSize(10);//
        p.setTipoDocumentoGestion("");//
        p.setTitular(""); //
        ResultClassEntity listarEvaluacionCampo =evaluacionCampoRespository.listarEvaluacionCampo(p);
        List<EvaluacionCampoDto> listaOcular = new ArrayList<EvaluacionCampoDto>();
        if(listarEvaluacionCampo.getData()!=null) {
            listaOcular=(List<EvaluacionCampoDto>) listarEvaluacionCampo.getData();
            if(listaOcular!=null && listaOcular.size()>=0) DocUtilInformeEvaluacion.procesarResultadoEvaluacion2(2,listaOcular,doc);
        }

        // Resultados de Observacion
            EvaluacionResumidoDto d = new EvaluacionResumidoDto();
            d.setIdPlanManejo(idPlanManejo);

            List<EvaluacionResumidoDto> lista = evaluacionRepository.listarEvaluacionResumido(d);
            List<EvaluacionResumidoDetalleDto> listaDetalle = new ArrayList<EvaluacionResumidoDetalleDto>();
            EvaluacionResumidoDto m = null;
            for (EvaluacionResumidoDto element : lista) {
                m = new EvaluacionResumidoDto();
                m.setIdEvaluacion(element.getIdEvaluacion());
                element.setListarEvaluacionDetalle(evaluacionDetalleRepository.listarEvaluacionDetalleResumido(m));
                listaDetalle=element.getListarEvaluacionDetalle();
            }
            if(listaDetalle!=null && listaDetalle.size()>=0) DocUtilInformeEvaluacion.procesarResultadoEvaluacion3(3,listaDetalle,doc);



        //CUADRO 1 Coordenadas UTM
        // tabla indice word 0
        List<InfBasicaAereaDetalleDto>  listaInfBasicaAereaDetalleDto=informacionBasicaRepository.listarInfBasicaAerea(tipoProceso,idPlanManejo,"PMFICINFBASUUMF");
        if(listaInfBasicaAereaDetalleDto!=null && listaInfBasicaAereaDetalleDto.size()>=0) DocUtilInformeEvaluacion.procesarCuadro1(4,listaInfBasicaAereaDetalleDto,doc);
        //CUADRO 2  :Especies de la DEMA
        // tabla indice word 1
        List<Anexo2Dto>  listaAnexo2Dto=censoForestalRepository.ResultadosPOConcesionesAnexos2( idPlanManejo,  tipoProceso, 3,null);
        // if(listaAnexo2Dto!=null && listaAnexo2Dto.size()>=0)
        DocUtilInformeEvaluacion.procesarCuadro2(5, (o.getAreaTotal().compareTo(BigDecimal.ZERO)==0 ?  BigDecimal.ONE : o.getAreaTotal()),listaAnexo2Dto,doc);
        //Cuadro 3 : Desplazamientos de los vertices del area de manejo del Plan de Manejo Forestal  Intermedio.Intermedio.
        // tabla indice word 2
        List<String>  listaC3=new ArrayList<>();
        if(listaC3!=null && listaC3.size()>=0) DocUtilInformeEvaluacion.procesarCuadro3(6,listaC3,doc);
        //Cuadro 4:Desplazamiento de los individuos  aprovechables del PMFI.
        // tabla indice word 3
        List<String>  listaC4=new ArrayList<>();
        if(listaC4!=null && listaC4.size()>=0) DocUtilInformeEvaluacion.procesarCuadro4(7,listaC4,doc);
        //Cuadro 5:Desplazamiento de los individuos semilleros del PMFI de la comunidad nativa
        // tabla indice word 4
        List<String>  listaC5=new ArrayList<>();
        if(listaC5!=null && listaC5.size()>=0) DocUtilInformeEvaluacion.procesarCuadro5(8,listaC5,doc);
        //Anexo 5
        // tabla indice word 5
        http://10.6.1.162/mcsniffs-rest/api/censoForestal/POConcesiones/Anexos/Anexo2?idPlanDeManejo=1441&tipoPlan=PMFIC
         listaAnexo2Dto=censoForestalRepository.ResultadosPOConcesionesAnexos2( idPlanManejo,  tipoProceso, 1,null);
        if(listaAnexo2Dto!=null && listaAnexo2Dto.size()>=0) DocUtilInformeEvaluacion.procesarAnexo5(9,listaAnexo2Dto,doc);
        //Anexo 7
        // tabla indice word 6
        http://10.6.1.162/mcsniffs-rest/api/censoForestal/POConcesiones/Anexos/Anexo2?idPlanDeManejo=1441&tipoPlan=PMFIC
        listaAnexo2Dto=censoForestalRepository.ResultadosAnexo7NoMaderable( idPlanManejo,  tipoProceso);
        if(listaAnexo2Dto!=null && listaAnexo2Dto.size()>=0) DocUtilInformeEvaluacion.procesarAnexo7(10,listaAnexo2Dto,doc);
        //Anexo 8
        // tabla indice word 7
        List<ListaEspecieDto>  listaEspecieDto=censoForestalRepository.ListaEspeciesInventariadasMaderables( idPlanManejo,  tipoProceso);
        if(listaEspecieDto!=null && listaEspecieDto.size()>=0) DocUtilInformeEvaluacion.procesarAnexo8(11,listaEspecieDto,doc);

        ByteArrayOutputStream b = new ByteArrayOutputStream();
        doc.write(b);
        doc.close();
        return new ByteArrayResource(b.toByteArray());
    }*/

    @Override
    @Transactional(rollbackFor = Exception.class)
    public ResultClassEntity registrarEvaluacionArchivo(EvaluacionDetalleDto evaluacionDetalleDto, MultipartFile fileEvaluacion, String idTipoDocumento) throws Exception {

        ResultClassEntity result = null;

        if (fileEvaluacion!=null) {
            result = serArchivo.registrarArchivoGeneralCod(fileEvaluacion, evaluacionDetalleDto.getIdUsuarioRegistro(), idTipoDocumento,"RUTCACONPGMF");
            if(result.getSuccess()){
                evaluacionDetalleDto.setIdArchivo(result.getCodigo());
            }
        }

        result = evaluacionDetalleRepository.registrarEvaluacionDetalle(evaluacionDetalleDto);

        return result;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public ResultClassEntity registrarEvaluacionAprovechamiento(EvaluacionAprovechamientoDto dto) throws Exception {
        ResultClassEntity result = null;
        result = new ResultClassEntity<>();

        ResultClassEntity r = evaluacionRepository.obtenerUltimaEvaluacion(dto.getIdPlanManejo());
       
        dto.setIdEvaluacion(r.getCodigo());
        result = evaluacionRepository.registrarEvaluacionAprovechamiento(dto);
        dto = (EvaluacionAprovechamientoDto) result.getData();
        if (dto.getDetalle().size() > 0) {
            for (EvaluacionDetalleAprovechamientoDto element : dto.getDetalle()) {
                element.setIdEvaluacion(dto.getIdEvaluacion());
                element.setIdUsuarioRegistro(dto.getIdUsuarioRegistro());
                result = evaluacionDetalleRepository.registrarEvaluacionDetalleAprovechamiento(element);
            }
        }
        result.setData(dto);
        return  result;
    }

    @Override
    public ResultClassEntity<EvaluacionAprovechamientoDto> listarEvaluacionAprovechamiento(ListarEvaluacionDto dto) throws Exception {

        ResultClassEntity result = new ResultClassEntity();

        EvaluacionAprovechamientoDto item = evaluacionRepository.listarEvaluacionAprovechamiento(dto);
        if(item != null){
            EvaluacionResumidoDto request = new EvaluacionResumidoDto();
            request.setIdEvaluacion(item.getIdEvaluacion());
            request.setCodigoEvaluacion(dto.getCodigoEvaluacion());
            item.setDetalle(evaluacionDetalleRepository.listarEvaluacionDetalleAprovechamiento(request));
        }
        result.setData(item);
        result.setSuccess(true);
        result.setMessage("se encontró información");
        return result;
    }

}
