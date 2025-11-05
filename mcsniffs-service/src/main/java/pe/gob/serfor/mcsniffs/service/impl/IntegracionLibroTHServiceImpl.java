package pe.gob.serfor.mcsniffs.service.impl;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import pe.gob.serfor.mcsniffs.dto.integracion.FiltroPlanManejo;
import pe.gob.serfor.mcsniffs.dto.integracion.FiltroSincronizacionMC;
import pe.gob.serfor.mcsniffs.dto.integracion.LothOperacionResponse;
import pe.gob.serfor.mcsniffs.entity.ResultClassEntity;
import pe.gob.serfor.mcsniffs.repository.IntegracionLibroTHRepository;
import pe.gob.serfor.mcsniffs.service.IntegracionLibroTHService;
import pe.gob.serfor.mcsniffs.service.util.ClientRest;

import java.util.List;

@Service
public class IntegracionLibroTHServiceImpl implements IntegracionLibroTHService {

    @Autowired
    IntegracionLibroTHRepository integracionLibroTHRepository;

    @Value("${spring.urlErgtf}")
    private String urlErgtf;

    private static ObjectMapper mapper;
    private static ObjectMapper getInstance() {
        if (mapper == null) {
            mapper = new ObjectMapper();
        }

        return mapper;
    }

    @Override
    public ResultClassEntity registrarLothOperacion(FiltroPlanManejo param, String token) throws Exception {

        ResultClassEntity result = new ResultClassEntity();
        String idCab="", idDet="";

        String datRpta;
        datRpta = ClientRest.post(this.urlErgtf+"integracionTH/consultarOperacionTH", getInstance().writeValueAsString(param), token);
        result = getInstance().readValue(datRpta, ResultClassEntity.class);

        List<LothOperacionResponse> pojos = mapper.convertValue(result.getData(), new TypeReference<List<LothOperacionResponse>>() { });

        for (LothOperacionResponse item:pojos) {
            result = integracionLibroTHRepository.registrarLothOperacion(item);
            idCab = idCab + result.getInformacion();
            idDet = idDet + result.getMessageExeption();
        }

        System.out.println("registrarLothOperacion idCab: "+idCab);
        System.out.println("registrarLothOperacion idDet: "+idDet);

        sincronizarMC("LothOperacion",idCab, token);
        sincronizarMC("LothOperacionDetalle",idDet, token);

        result.setInformacion(null);
        result.setMessageExeption(null);

        return result;
    }

    public void sincronizarMC(String noTabla, String ids, String token) throws Exception{

        ResultClassEntity result = new ResultClassEntity();
        FiltroSincronizacionMC param = new FiltroSincronizacionMC();
        param.setNoTabla(noTabla);
        param.setIds(ids);

        String datRpta;
        datRpta = ClientRest.post(this.urlErgtf+"integracionTH/sincronizarMC", getInstance().writeValueAsString(param), token);
        result = getInstance().readValue(datRpta, ResultClassEntity.class);

    }


}
