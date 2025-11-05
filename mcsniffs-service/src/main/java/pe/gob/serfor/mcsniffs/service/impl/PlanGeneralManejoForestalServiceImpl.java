package pe.gob.serfor.mcsniffs.service.impl;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

import javax.mail.search.DateTerm;

import com.google.gson.Gson;
import com.google.gson.internal.LinkedTreeMap;
import org.apache.logging.log4j.LogManager;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import pe.gob.serfor.mcsniffs.entity.*;
import pe.gob.serfor.mcsniffs.entity.Dto.Usuario.PerfilNotificacion;
import pe.gob.serfor.mcsniffs.entity.Dto.Usuario.UsuarioDto;
import pe.gob.serfor.mcsniffs.entity.Dto.PlanGeneralManejoForestal.PGMFEnvioCorreo;
import pe.gob.serfor.mcsniffs.entity.Parametro.PlanManejoForestalContratoDto;
import pe.gob.serfor.mcsniffs.repository.GenericoRepository;
import pe.gob.serfor.mcsniffs.repository.PlanGeneralManejoForestalRepository;
import pe.gob.serfor.mcsniffs.repository.RegenteRepository;
import pe.gob.serfor.mcsniffs.repository.TituloHabilitantePersonaRepository;
import pe.gob.serfor.mcsniffs.repository.util.Constantes;
import pe.gob.serfor.mcsniffs.service.EmailService;
import pe.gob.serfor.mcsniffs.service.PlanGeneralManejoForestalService;
import pe.gob.serfor.mcsniffs.service.PlanManejoService;
import pe.gob.serfor.mcsniffs.service.ServicioExternoService;



@Service
public class PlanGeneralManejoForestalServiceImpl implements PlanGeneralManejoForestalService{
    /**
     * @autor: JaquelineDB [27-08-2021]
     * @modificado: 
     * @descripción: {repositorio del plan de manejo forestal}
     */
    private static final org.apache.logging.log4j.Logger log = LogManager.getLogger(PlanGeneralManejoForestalServiceImpl.class);

    @Autowired
    PlanGeneralManejoForestalRepository repo;

    @Autowired
    private EmailService emailService;

    @Autowired
    private GenericoRepository genericoRepository;

    @Autowired
    PlanManejoService planManejoService;

    @Autowired
    private ServicioExternoService serExt;

    @Autowired
    RegenteRepository regenteRepository;

    @Autowired
    private TituloHabilitantePersonaRepository tituloHabilitantePersonaRepository;

    @Value("${spring.urlSeguridad}")
    private String urlSeguridad;
    /**
     * @autor: JaquelineDB [27-08-2021]
     * @modificado: Harry Coa [01-09-2021]
     * @descripción: { registrar el plan de manejo forestal }
     * @param: List<PlanGeneralManejoForestalEntity>
     */
    @Override
    public ResultClassEntity registrarPlanManejoForestal(List<PlanGeneralManejoForestalEntity> list) throws Exception {
        return repo.registrarPlanManejoForestal(list);
    }

    /**
     * @autor: Harry Coa [31-08-2021]
     * @modificado:
     * @descripción: { ontiene el contrato seleccionado para PGMF}
     * @param: idContrato
     */
    @Override
    public ResultClassEntity obtenerContrato(ContratoEntity obj) throws Exception {
        return repo.obtenerContrato(obj);
    }

    /**
     * @autor: Harry Coa [31-08-2021]
     * @modificado:
     * @descripción: { lista el filtro de contratos para PGMF}
     * @param: idContrato = null o 0
     */
    @Override
    public ResultClassEntity<List<PlanManejoForestalContratoDto>> listarFiltroContrato() throws Exception {
        return repo.listarFiltroContrato();
    }


    /**
     * @autor: JaquelineDB [31-08-2021]
     * @modificado: 
     * @descripción: {lista los contratos vigentes sin plan de manejo}
     * @param:idContrato
     */
    @Override
    public ResultEntity<PlanManejoContratoEntity> listarContratosVigentes(Integer idContrato) {
        return repo.listarContratosVigentes(idContrato);
    }
    
    /**
     * @autor: JaquelineDB [31-08-2021]
     * @modificado: 
     * @descripción: {actualizar el plan de manejo forestal}
     * @param:PlanGeneralManejoForestalEntity
     */
    @Override
    public ResultClassEntity actualizarPlanManejoForestal(PlanGeneralManejoForestalEntity obj) {
        return repo.actualizarPlanManejoForestal(obj);
    }

    /*
    @Override
    @Transactional(rollbackFor = Exception.class)
    public ResultClassEntity enviarEvaluacion(PGMFEnvioCorreo obj,Integer flagSerfor) throws Exception{

        planManejoService.cambiarEstadoPlanManejo(obj.getIdPlanManejo(), obj.getIdUsuario());

        ResultClassEntity envio = new ResultClassEntity();
        String nombreCompleto = null;
        List<UsuarioDto> infoGeneral = new ArrayList<>();
        ResultEntity data = null;
        obj.setEmailRegente(obj.getEmailRegente()!=null?obj.getEmailRegente():"");
        // Fin httpservletrequest
        Date date = new Date();
        String fecha = "";
        if(obj.getFecha() != null)
            fecha = new SimpleDateFormat("dd/MM/yyyy").format(obj.getFecha());

        else{

              fecha = new SimpleDateFormat("dd/MM/yyyy").format(date);
        }
        TituloHabilitantePersonaInput titular = new TituloHabilitantePersonaInput();
        titular.setIdPlanManejo(obj.getIdPlanManejo());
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
                }
            }
        }

        if (obj.getCorreo()!=null) {
            String[] mails;
            if(!correoRepresentante.isEmpty() && !correoRegente.isEmpty()){
                mails = new String[]{correo, correoRepresentante, correoRegente};
            }else if(!correoRepresentante.isEmpty() && correoRegente.isEmpty()){
                mails = new String[]{correo, correoRepresentante};
            }else if(correoRepresentante.isEmpty() && !correoRegente.isEmpty()){
                mails = new String[]{correo, correoRegente};
            }else{
                mails = new String[]{correo};
            }
            EmailEntity mail=new EmailEntity();
            if(obj.getTipoPlan()!=null &&obj.getTipoPlan().equals(Constantes.PLAN_TYPE_POCC)){
                mail.setSubject("Plan Operativo para concesiones forestales presentado a Mesa de Partes");
            }
            else if(obj.getTipoPlan()!=null && obj.getTipoPlan().equals(Constantes.PLAN_TYPE_DEMA)) {
                mail.setSubject("Plan DEMA presentado a Mesa de Partes");
            }
            else if(obj.getTipoPlan()!=null && obj.getTipoPlan().equals(Constantes.PLAN_TYPE_PGMF)) {
                mail.setSubject("Plan General de Manejo Forestal presentado a Mesa de Partes");
            }else  {
                mail.setSubject("Plan de Manejo Forestal");
            }

            //if(flagSerfor.equals(1)){
           
            //EmailEntity mailSerfor=new EmailEntity();

            //mailSerfor.setSubject("Plan de Manejo CITES");
            //Gson gson = new Gson();
            //String token= ((ServletRequestAttributes) RequestContextHolder.getRequestAttributes()).getRequest().getHeader("Authorization");

            //PerfilNotificacion user= new PerfilNotificacion();
            //user.setCodigoAplicacion("MC");
            //user.setCodigoPerfil("SER000002");
            //ResultEntity responseApiExt = serExt.ejecutarServicio(urlSeguridad+"usuario/perfilNotificacionUsuarioFiltrarCodigoPerfil", gson.toJson(user), token);

            //if(responseApiExt.getIsSuccess()){

            //    if(!responseApiExt.getMessage().equals("Información no encontrada"))
            //    {
            //    ResultEntity resultApiExt = gson.fromJson( responseApiExt.getMessage(), ResultEntity.class);

            //        String[] mailsSerfor = new String[resultApiExt.getData().size()];
            //        int cont = 0;
            //        for(Object item: resultApiExt.getData().stream().toArray()){
            //            LinkedTreeMap<Object,Object> val = (LinkedTreeMap) item;
            //            mailsSerfor[cont]=val.get("email").toString();
            //            cont++;
            //        }

            //        mailSerfor.setEmail(mailsSerfor);

            //        String tiempo = "1 a&ntilde;o ";
            //        String codRegion="25";//region ucayali
            //        if (obj.getIdDepartamento()!=null && obj.getIdDepartamento().equals(codRegion)) {
            //            tiempo = "6 meses";
            //        }
            //        String body="<html><head>"
            //                +"<meta http-equiv=Content-Type content='text/html; charset=windows-1252'>"
            //                +"<meta name=Generator content='Microsoft Word 15 (filtered)'>"
            //                +"</head>"
            //                +"<body lang=ES-PE style='word-wrap:break-word'>"
            //                +"<div class=WordSection1>"
            //                +"<p class=MsoNormal><span lang=ES>Estimado(s) </span> "+titularName+":</p>"
            //                +"<br>"
            //                +"<p class=MsoNormal><span lang=ES>  Se le informa que el Plan de Manejo "+obj.getIdPlanManejo().toString()+" ha sido enviado con éxito."
            //                +" Asimismo, se comunica que la solicitud de plan de manejo presentada contempla especies CITES.</span></p>"
            //                +"<br><br><br>"
            //                +"<p class=MsoNormal><b><i><span lang=ES>Atte. MCSniffs</span></i></b><i></i></p>"
            //                +"</div></body></html>";

            //        mailSerfor.setContent(body);
            //        emailService.sendEmail(mailSerfor);
            //    }
            //}

           //}

              mail.setEmail(mails);

 
 
            String tiempo = "1 a&ntilde;o ";
            String codRegion="25";//region ucayali
            if (obj.getIdDepartamento()!=null && obj.getIdDepartamento().equals(codRegion)) {
                tiempo = "6 meses";
            }
            String body="<html><head>"
            +"<meta http-equiv=Content-Type content='text/html; charset=windows-1252'>"
            +"<meta name=Generator content='Microsoft Word 15 (filtered)'>"
            +"</head>"
            +"<body lang=ES-PE style='word-wrap:break-word'>"
            +"<div class=WordSection1>"
            +"<p class=MsoNormal><span lang=ES>Estimado(s) </span> "+titularName+":</p>"
            +"<br>"
            +"<p class=MsoNormal><span lang=ES>  Se le informa que el Plan de Manejo "+obj.getIdPlanManejo().toString()+" fue enviado a Mesa de Partes con éxito."
            +"Recordarle que si Mesa de Partes realiza alguna observación de los requisitos del "+obj.getTipoPlan()+" presentado, estas deberán ser subsanadas conforme al plazo estabblecido por ley</span></p>"
            +"<br><br><br>"
            +"<p class=MsoNormal><b><i><span lang=ES>Atte. MCSniffs</span></i></b><i></i></p>"
            +"</div></body></html>";

            mail.setContent(body);
            Boolean smail = emailService.sendEmail(mail);
            if(smail){
                envio.setSuccess(true);
               planManejoService.cambiarEstadoPlanManejo(obj.getIdPlanManejo(), obj.getIdUsuario());
                envio.setMessage("Correo Enviado Correctamente.");
            }else{
                envio.setSuccess(true);
                envio.setMessage("No se envió el Correo.");
            }
        }

        return envio;
    }*/

    /**
     * @autor: JaquelineDB [29-09-2021]
     * @modificado: 
     * @descripción: {listar el ubigeo de un contrato}
     * @param:idContrato
     */
    @Override
    public ResultEntity<UbigeoArffsEntity> listarUbigeoContratos(Integer idContrato) {
        return repo.listarUbigeoContratos(idContrato);
    }

}
