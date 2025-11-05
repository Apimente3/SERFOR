package pe.gob.serfor.mcsniffs.service.impl.aprovechamiento;

import java.util.ArrayList;
import java.util.List;

import com.google.gson.Gson;
import org.json.JSONObject;
import org.json.simple.parser.JSONParser;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import pe.gob.serfor.mcsniffs.entity.*;
import pe.gob.serfor.mcsniffs.entity.CoreCentral.UbigeoRequest;
import pe.gob.serfor.mcsniffs.entity.Dto.Aprovechamiento.ReformulacionBandejaDto;
import pe.gob.serfor.mcsniffs.entity.Parametro.Page;
import pe.gob.serfor.mcsniffs.entity.Parametro.Pageable;
import pe.gob.serfor.mcsniffs.entity.Parametro.PlanManejoDto;
import pe.gob.serfor.mcsniffs.entity.espacial.UbigeoEntity;
import pe.gob.serfor.mcsniffs.repository.aprovechamiento.ReformulacionRepository;
import pe.gob.serfor.mcsniffs.repository.util.Constantes;
import pe.gob.serfor.mcsniffs.service.ServicioExternoService;
import pe.gob.serfor.mcsniffs.service.aprovechamiento.ReformulacionService;

@Service("ReformulacionService")
public class ReformulacionServiceImpl implements ReformulacionService{

    @Autowired
    private ReformulacionRepository repository;

    @Value("${spring.urlMcsniffsCoreCentral}")
    private String urlCoreCentral;

    @Autowired
    private ServicioExternoService serExt;

     @Override
     public ResultClassEntity listarContratoReformulacion(String documento,String idTipoPlan) {

         return repository.listarContratoReformulacion(documento, idTipoPlan);
     }

     @Override
     public ResultClassEntity listarPlanManejoReformulacion(Integer idContrato,String codigoTipoPlan){
        return repository.listarPlanManejoReformulacion(idContrato,codigoTipoPlan);
     }

     @Override
     public ResultClassEntity validarVigenciaContratoReformulacion(Integer idContrato,Integer idPlanManejo){
        return repository.validarVigenciaContratoReformulacion(idContrato,idPlanManejo);
     }



    @Override
    public Pageable<List<ReformulacionBandejaDto>> listarBandeja(Integer idPlanManejo, Integer nroSolicitud, String codigoEstado,
    Integer  idTipoPlan, String codigoTipoPlan,String nroDocumento,
    Page page ) throws Exception {

        return repository.listarBandeja(idPlanManejo, nroSolicitud, codigoEstado,  idTipoPlan,  codigoTipoPlan, nroDocumento,page);
    }
    @Override
    public Pageable<List<ReformulacionBandejaDto>> listarBandejaEval(Integer idPlanManejo, Integer nroSolicitud, String codigoEstado,String tipoTH,
                                                                             String ubigeos, Page page,String token ) throws Exception {
        UbigeoRequest request = new UbigeoRequest();
        request.setUbigeo(ubigeos);

        Gson gson = new Gson();
        ResultEntity responseApiExt = serExt.ejecutarServicio(urlCoreCentral+"coreCentral/obtenerUbigeoArffs", gson.toJson(request), token);
        JSONObject json_transform = null;
        json_transform = new JSONObject(responseApiExt.getMessage());
        ubigeos=json_transform.get("data").toString();

        return repository.listarBandejaEval(idPlanManejo, nroSolicitud, codigoEstado,tipoTH, ubigeos ,page);
    }


    @Override
    @Transactional(rollbackFor = Exception.class)
    public ResultClassEntity<PlanManejoEntity> registrarPlanManejoReformulacion(PlanManejoEntity planManejoEntity)
                    throws Exception {
            ResultClassEntity<PlanManejoEntity> result = repository.registrarPlanManejoReformulacion(planManejoEntity);

            return result;
    }
    @Override
    @Transactional(rollbackFor = Exception.class)
    public ResultClassEntity<PlanManejoEntity> reformularPlanManejo(PlanManejoEntity planManejoEntity)
                    throws Exception {
            ResultClassEntity<PlanManejoEntity> result = repository.reformularPlanManejo(planManejoEntity);

            return result;
    }

        
}
