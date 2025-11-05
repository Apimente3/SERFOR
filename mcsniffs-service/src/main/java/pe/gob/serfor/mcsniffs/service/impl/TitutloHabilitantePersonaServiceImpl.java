package pe.gob.serfor.mcsniffs.service.impl;

import com.google.gson.Gson;
import org.json.JSONObject;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import pe.gob.serfor.mcsniffs.entity.CoreCentral.UbigeoRequest;
import pe.gob.serfor.mcsniffs.entity.Dto.TituloHabilitante.TituloHabilitanteDTO;
import pe.gob.serfor.mcsniffs.entity.Dto.TituloHabilitante.TituloHabilitantePersonaDTO;
import pe.gob.serfor.mcsniffs.entity.ResultClassEntity;
import pe.gob.serfor.mcsniffs.entity.ResultEntity;
import pe.gob.serfor.mcsniffs.entity.TituloHabilitantePersona;
import pe.gob.serfor.mcsniffs.entity.TituloHabilitantePersonaInput;
import pe.gob.serfor.mcsniffs.repository.TituloHabilitantePersonaRepository;
import pe.gob.serfor.mcsniffs.service.LogAuditoriaService;
import pe.gob.serfor.mcsniffs.service.ServicioExternoService;
import pe.gob.serfor.mcsniffs.service.TituloHabilitantePersonaService;

import java.util.List;

@Service
public class TitutloHabilitantePersonaServiceImpl implements TituloHabilitantePersonaService {
    /**
     * @autor: JaquelineDB [13-06-2021]
     * @modificado:
     * @descripción: {Servicio de Proceso oferta en esta clase consultan
     * todo lo referente a esta tabla}
     *
     */
    @Value("${spring.urlMcsniffsCoreCentral}")
    private String urlCoreCentral;

    @Autowired
    TituloHabilitantePersonaRepository planManejoTHRepository;
    @Autowired
    TituloHabilitantePersonaRepository tituloHabilitantePersonaRepository;
   
    @Autowired
    LogAuditoriaService logAuditoriaService;

    @Autowired
    private ServicioExternoService serExt;

    /**
     * @autor: JaquelineDB [13-06-2021]
     * @modificado:
     * @descripción: {Guarda e proceso en oferta}
     * @param:consulta
     */
    

    /**
     * @autor: JaquelineDB [15-06-2021]
     * @modificado:
     * @descripción: {Lista los procesos en oferta}
     * @param:consulta
     */
    @Override
    public ResultClassEntity listarTituloHabilitantePersona(TituloHabilitantePersonaInput obj) {
        var result = planManejoTHRepository.listarTituloHabilitantePersona(obj);

        //UbigeoRequest request = new UbigeoRequest();
        //for(var item: (List<TituloHabilitantePersona>)result.getData())
        //{
        //    request.setUbigeo(item.getCodigoUbigeo());
        //    Gson gson = new Gson();
        //    ResultEntity responseApiExt = serExt.ejecutarServicio(urlCoreCentral+"coreCentral/ubigeoObtenerDetalle", gson.toJson(request), token);
        //    JSONObject json_transform = new JSONObject(responseApiExt.getMessage());

        //    item.setDepartamento(json_transform.getJSONObject("data").get("nomDepartamento").toString());
        //    item.setProvincia(json_transform.getJSONObject("data").get("nomProvincia").toString());
        //    item.setDistrito(json_transform.getJSONObject("data").get("nomDistrito").toString());
        //}

        return result;
    }

    @Override
    public ResultClassEntity listarPorTHID(Integer id) {
        return tituloHabilitantePersonaRepository.listarPorTHID(id);
    }

    @Override
    public ResultClassEntity insertar(TituloHabilitantePersonaDTO tituloHabilitantePersonaDTO,String token) {

        UbigeoRequest request = new UbigeoRequest();
        if(tituloHabilitantePersonaDTO.getUbigeoNotificacion().length()>0) {
            request.setUbigeo(tituloHabilitantePersonaDTO.getUbigeoNotificacion());
            Gson gson = new Gson();
            ResultEntity responseApiExt = serExt.ejecutarServicio(urlCoreCentral+"coreCentral/ubigeoObtenerDetalle", gson.toJson(request), token);
            JSONObject json_transform = new JSONObject(responseApiExt.getMessage());

            tituloHabilitantePersonaDTO.setDepartamento(json_transform.getJSONObject("data").get("nomDepartamento").toString());
            tituloHabilitantePersonaDTO.setProvincia(json_transform.getJSONObject("data").get("nomProvincia").toString());
            tituloHabilitantePersonaDTO.setDistrito(json_transform.getJSONObject("data").get("nomDistrito").toString());
        }
        return tituloHabilitantePersonaRepository.insertar(tituloHabilitantePersonaDTO);
    }

    @Override
    public ResultClassEntity actualizar(TituloHabilitantePersonaDTO tituloHabilitantePersonaDTO,String token) {

        UbigeoRequest request = new UbigeoRequest();
        if(tituloHabilitantePersonaDTO.getUbigeoNotificacion().length()>0) {
            request.setUbigeo(tituloHabilitantePersonaDTO.getUbigeoNotificacion());
            Gson gson = new Gson();
            ResultEntity responseApiExt = serExt.ejecutarServicio(urlCoreCentral+"coreCentral/ubigeoObtenerDetalle", gson.toJson(request), token);
            JSONObject json_transform = new JSONObject(responseApiExt.getMessage());

            tituloHabilitantePersonaDTO.setDepartamento(json_transform.getJSONObject("data").get("nomDepartamento").toString());
            tituloHabilitantePersonaDTO.setProvincia(json_transform.getJSONObject("data").get("nomProvincia").toString());
            tituloHabilitantePersonaDTO.setDistrito(json_transform.getJSONObject("data").get("nomDistrito").toString());
        }
        return tituloHabilitantePersonaRepository.actualizar(tituloHabilitantePersonaDTO);
    }

   
}
