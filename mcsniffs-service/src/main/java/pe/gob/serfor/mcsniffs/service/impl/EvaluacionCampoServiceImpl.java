package pe.gob.serfor.mcsniffs.service.impl;

import java.util.ArrayList;
import java.util.List;

import javax.servlet.http.HttpServletRequest;

import org.json.JSONObject;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import com.google.gson.Gson;
import com.google.gson.internal.LinkedTreeMap;

import pe.gob.serfor.mcsniffs.entity.CoreCentral.UbigeoRequest;
import pe.gob.serfor.mcsniffs.entity.EmailEntity;
import pe.gob.serfor.mcsniffs.entity.ResultClassEntity;
import pe.gob.serfor.mcsniffs.entity.ResultEntity;
import pe.gob.serfor.mcsniffs.entity.EvalucionCampo.EvaluacionCampoArchivoEntity;
import pe.gob.serfor.mcsniffs.entity.EvalucionCampo.EvaluacionCampoDetalleEntity;
import pe.gob.serfor.mcsniffs.entity.EvalucionCampo.EvaluacionCampoEntity;
import pe.gob.serfor.mcsniffs.entity.EvalucionCampo.EvaluacionCampoInfraccionEntity;
import pe.gob.serfor.mcsniffs.entity.EvalucionCampo.EvaluacionCampoNotificar;
import pe.gob.serfor.mcsniffs.entity.EvalucionCampo.InfraccionEntity;
import pe.gob.serfor.mcsniffs.repository.EvaluacionCampoRespository;
import pe.gob.serfor.mcsniffs.service.EmailService;
import pe.gob.serfor.mcsniffs.service.EvaluacionCampoService;
import pe.gob.serfor.mcsniffs.service.ServicioExternoService;
import pe.gob.serfor.mcsniffs.entity.Dto.EvaluacionCampoInfraccion.EvaluacionCampoDto;
import pe.gob.serfor.mcsniffs.entity.Dto.Usuario.UsuarioDto;
@Service("EvaluacionCampoService")
public class EvaluacionCampoServiceImpl implements EvaluacionCampoService{
    @Value("${spring.urlSeguridad}")
    private String urlSeguridad;
    @Value("${spring.urlMcsniffsCoreCentral}")
    private String urlCoreCentral;
@Autowired
EvaluacionCampoRespository serEvaCampo;
@Autowired
private EmailService serMail;

@Autowired
private EmailService emailService;
@Autowired
private ServicioExternoService serExt;

@Override
public ResultClassEntity registroEvaluacionCampo(EvaluacionCampoEntity request) {
    // TODO Auto-generated method stub
    ResultClassEntity  result = new ResultClassEntity();

    result = serEvaCampo.registroEvaluacionCampo(request);
     if(result.getSuccess()){
       if(request.getCodigoPerfil()!=null && request.getCodigoPerfil()!="" &&   request.getCodigoPerfil().equals("FUN000008")){
         
           Gson gson = new Gson();
                String token= ((ServletRequestAttributes) RequestContextHolder.getRequestAttributes()).getRequest().getHeader("Authorization");

                UsuarioDto user= new UsuarioDto();
                user.setUbigeos(request.getUbigeos());
                user.setCodigoPerfil(request.getCodigoPerfil());
                user.setCodigoAplicacion(request.getCodigoAplicacion());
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

                    email.setSubject("Registro de Inspección Ocular");
                    email.setEmail(mails);

                    String body="<html><head>"
                            +"<meta http-equiv=Content-Type content='text/html; charset=utf-8'>"
                            +"<meta name=Generator content='Microsoft Word 15 (filtered)'>"
                            +"</head>"
                            +"<body lang=ES-PE style='word-wrap:break-word'>"
                            +"<div class=WordSection1>"
                            +"<p class=MsoNormal><span lang=ES>Estimado(a)s:</span>"+"AUTIRIDADES SERFOR"+" </p>"
                            +"<br>"
                            +"<p class=MsoNormal><span lang=ES>  Se le informa que se ha registrado la soliciud de Inspección Ocular Nro "+   result.getCodigo()+" </span></p>"
                            +"<p class=MsoNormal><span lang=ES>  Recordarle que tiene que evaluar la Inspeccion Ocular, deberán ser presentadas conforme al plazo establecido por ley (10 días hábiles)</span></p>"
                            +"<br><br><br>"
                            +"<p class=MsoNormal><b><i><span lang=ES>Atte. MCSniffs</span></i></b><i></i></p>"
                            +"</div></body></html>";
                    email.setContent(body);
                    emailService.sendEmail(email);
                }
       }
     }
    return result;


}

@Override
public ResultClassEntity obtenerEvaluacionOcular(EvaluacionCampoEntity request) {
    // TODO Auto-generated method stub
    return serEvaCampo.obtenerEvaluacionOcular(request);
}

    @Override
    public ResultClassEntity obtenerEvaluacionCampo(EvaluacionCampoEntity request) {
        // TODO Auto-generated method stub
        return serEvaCampo.obtenerEvaluacionCampo(request);
    }
    @Override
   public  ResultClassEntity obtenerEvaluacionCampoNotificar(EvaluacionCampoEntity request) {
        // TODO Auto-generated method stub
        return serEvaCampo.obtenerEvaluacionCampoNotificar(request);
    }
   @Override
   public  ResultClassEntity eliminarEvaluacionCampoNotificar(EvaluacionCampoNotificar request) {
        // TODO Auto-generated method stub
        return serEvaCampo.eliminarEvaluacionCampoNotificar(request);
    }




@Override
public ResultClassEntity registroEvaluacionCampoArchivo(
        EvaluacionCampoArchivoEntity request) {
    // TODO Auto-generated method stub
    return serEvaCampo.registroEvaluacionCampoArchivo(request);
}
    @Override
    public ResultClassEntity eliminarEvaluacionCampoArchivo(
            EvaluacionCampoArchivoEntity request) {
        // TODO Auto-generated method stub
        return serEvaCampo.eliminarEvaluacionCampoArchivo(request);
    }
    @Override
    public ResultClassEntity NotificacionEvaluacionCampo(
            EvaluacionCampoEntity request,HttpServletRequest request1) {
        // TODO Auto-generated method stub

        ResultClassEntity result = serEvaCampo.obtenerEvaluacionCampo(request);

                EvaluacionCampoEntity obj1 =(EvaluacionCampoEntity) result.getData();

                  Gson gson = new Gson();
              String[] mails=new String[1];
              String estado="";

                   UsuarioDto user= new UsuarioDto();
                        user.setIdUsuarioFiltrar(obj1.getIdUsuarioRegistro());
                        String token= request1.getHeader("Authorization");
                        ResultEntity responseApiExt = serExt.ejecutarServicio(urlSeguridad+"usuario/ObtenerUsuarioID", gson.toJson(user), token);
                        ResultEntity resultApiExt = gson.fromJson( responseApiExt.getMessage(), ResultEntity.class);
                        Integer cont=0;
                        List<EvaluacionCampoEntity> list= new ArrayList<>();
                        list.add(obj1);
                        mails=new String[list.size()];
                        for(Object item: resultApiExt.getData().stream().toArray()){
                            LinkedTreeMap<Object,Object> val = (LinkedTreeMap) item;
                            mails[cont]=val.get("usuario").toString();
                            mails[0]= val.get("usuario").toString();

                            cont++;
                        }


                if(request.getIdEvaluacionCampoEstado()==2){

                     
                         estado ="<p class=MsoNormal><span lang=ES>  Se encuentra en Proceso.</span></p>";

                   }
                    else{

                      //  mails[0]= request.getEmail();
                       estado ="<p class=MsoNormal><span lang=ES>  Se encuentra Suspendido/Reprogramando.</span></p>";
                    }

                  
                    EmailEntity mail=new EmailEntity();
                    mail.setSubject("SERFOR::Evaluación de Campo Nº "+(obj1.getIdEvaluacionCampo()!=null?(obj1.getIdEvaluacionCampo()).toString():""));
                    mail.setEmail(mails);
                    String body="<html><head>"
                            +"<meta http-equiv=Content-Type content='text/html; charset=windows-1252'>"
                            +"<meta name=Generator content='Microsoft Word 15 (filtered)'>"
                            +"</head>"
                            +"<body lang=ES-PE style='word-wrap:break-word'>"
                            +"<div class=WordSection1>"
                            +"<p class=MsoNormal><span lang=ES>Estimado(a):</span></p>"
                            +"<p class=MsoNormal><span lang=ES>  El Código Evaluación de Campo : "+ (obj1.getIdEvaluacionCampo()!=null?(obj1.getIdEvaluacionCampo()).toString():"")	+" El Código Plan de Manejo : "+  (obj1.getIdPlanManejo()!=null?(obj1.getIdPlanManejo()).toString():"")+" </span></p>"
                            +estado 
                            +"<p class=MsoNormal><b><i><span lang=ES>Nota:</span></i></b><i> no responder este correo automático.</i></p>"
                            +"</div></body></html>";
                    mail.setContent(body);
                    Boolean smail = serMail.sendEmail(mail);
                    if(smail){
                      return serEvaCampo.NotificacionEvaluacionCampo(request);
                        //  result.setInformacion("Correo Enviado Evaluación de Campo Nº "+result.getCodigo().toString());
                    }
                    else{

                        result.setSuccess(false);
                        result.setMessage("Ocurrio un error al notificar vuelva a intentar");
                      return result;
                    }
                

    }
 @Override
    public ResultClassEntity notificacionFinalizarInspeccionOcular(
            EvaluacionCampoEntity request,HttpServletRequest request1) {
        // TODO Auto-generated method stub

        ResultClassEntity result = serEvaCampo.obtenerEvaluacionCampo(request);

                EvaluacionCampoEntity obj1 =(EvaluacionCampoEntity) result.getData();

                  Gson gson = new Gson();
              String[] mails=new String[1];
              String estado="";

                   UsuarioDto user= new UsuarioDto();
                        user.setIdUsuarioFiltrar(obj1.getIdUsuarioRegistro());
                        String token= request1.getHeader("Authorization");
                        ResultEntity responseApiExt = serExt.ejecutarServicio(urlSeguridad+"usuario/ObtenerUsuarioID", gson.toJson(user), token);
                        ResultEntity resultApiExt = gson.fromJson( responseApiExt.getMessage(), ResultEntity.class);
                        Integer cont=0;
                        List<EvaluacionCampoEntity> list= new ArrayList<>();
                        list.add(obj1);
                        mails=new String[list.size()];
                        for(Object item: resultApiExt.getData().stream().toArray()){
                            LinkedTreeMap<Object,Object> val = (LinkedTreeMap) item;
                            mails[cont]=val.get("usuario").toString();
                            mails[0]= val.get("usuario").toString();

                            cont++;
                        }


        
                     
                         estado ="<p class=MsoNormal><span lang=ES>  Se finalizo la inspección ocular.</span></p>";
                   
                
                  
                    EmailEntity mail=new EmailEntity();
                    mail.setSubject("SERFOR::Evaluación de Campo Nº "+(obj1.getIdEvaluacionCampo()!=null?(obj1.getIdEvaluacionCampo()).toString():""));
                    mail.setEmail(mails);
                    String body="<html><head>"
                            +"<meta http-equiv=Content-Type content='text/html; charset=windows-1252'>"
                            +"<meta name=Generator content='Microsoft Word 15 (filtered)'>"
                            +"</head>"
                            +"<body lang=ES-PE style='word-wrap:break-word'>"
                            +"<div class=WordSection1>"
                            +"<p class=MsoNormal><span lang=ES>Estimado(a):</span></p>"
                            +"<p class=MsoNormal><span lang=ES>  El Código Evaluación de Campo : "+ (obj1.getIdEvaluacionCampo()!=null?(obj1.getIdEvaluacionCampo()).toString():"")	+" El Código Plan de Manejo : "+  (obj1.getIdPlanManejo()!=null?(obj1.getIdPlanManejo()).toString():"")+" </span></p>"
                            +estado 
                            +"<p class=MsoNormal><b><i><span lang=ES>Nota:</span></i></b><i> no responder este correo automático.</i></p>"
                            +"</div></body></html>";
                    mail.setContent(body);
                    Boolean smail = serMail.sendEmail(mail);
                    if(smail){
                      return serEvaCampo.NotificacionEvaluacionCampo(request);
                        //  result.setInformacion("Correo Enviado Evaluación de Campo Nº "+result.getCodigo().toString());
                    }
                    else{

                        result.setSuccess(false);
                        result.setMessage("Ocurrio un error al notificar vuelva a intentar");
                      return result;
                    }
                

    }
    @Override
    public ResultClassEntity obtenerEvaluacionCampoArchivo(EvaluacionCampoArchivoEntity request) {
        // TODO Auto-generated method stub
        return serEvaCampo.obtenerEvaluacionCampoArchivo(request);
    }

    @Override
    public ResultClassEntity listarEvaluacionCampo(
        EvaluacionCampoDto request) {
        // TODO Auto-generated method stub
        return serEvaCampo.listarEvaluacionCampo(request);
    }
    @Override
    public ResultClassEntity listarPorSeccionEvaluacionCampoArchivo(
            EvaluacionCampoArchivoEntity request) {
        // TODO Auto-generated method stub
        return serEvaCampo.listarPorSeccionEvaluacionCampoArchivo(request);
    }
    @Override
    public ResultClassEntity listarEvaluacionCampoArchivoInspeccion(
            EvaluacionCampoArchivoEntity request) {
        // TODO Auto-generated method stub
        return serEvaCampo.listarEvaluacionCampoArchivoInspeccion(request);
    }

    @Override
    public ResultClassEntity filtrarEvaluacion( EvaluacionCampoDto req,String token) {
        // TODO Auto-generated method stub
        UbigeoRequest request = new UbigeoRequest();
        request.setUbigeo(req.getUbigeos());

        Gson gson = new Gson();
        ResultEntity responseApiExt = serExt.ejecutarServicio(urlCoreCentral+"coreCentral/obtenerUbigeoArffs", gson.toJson(request), token);
        JSONObject json_transform = null;
        json_transform = new JSONObject(responseApiExt.getMessage());
        req.setUbigeos(json_transform.get("data").toString());

        return serEvaCampo.filtrarEvaluacion(req);
    }

}
