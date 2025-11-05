package pe.gob.serfor.mcsniffs.service.impl;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import pe.gob.serfor.mcsniffs.dto.integracion.FiltroGuias;
import pe.gob.serfor.mcsniffs.dto.integracion.FiltroSincronizacionMC;
import pe.gob.serfor.mcsniffs.dto.integracion.GuiaResponse;
import pe.gob.serfor.mcsniffs.entity.ResultClassEntity;
import pe.gob.serfor.mcsniffs.repository.IntegracionGuiaRepository;
import pe.gob.serfor.mcsniffs.repository.IntegracionTituloHabilitanteRepository;
import pe.gob.serfor.mcsniffs.service.IntegracionGuiaService;
import pe.gob.serfor.mcsniffs.service.util.ClientRest;

import java.util.List;

@Service
public class IntegracionGuiaServiceImpl implements IntegracionGuiaService {

    @Autowired
    IntegracionGuiaRepository integracionGuiaRepository;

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
    public ResultClassEntity registrarGuia(FiltroGuias param, String token) throws Exception {

        ResultClassEntity result = new ResultClassEntity();

        String datRpta;
        String idCab="", idDet="";
        datRpta = ClientRest.post(this.urlErgtf+"integracionTH/consultarGuias", getInstance().writeValueAsString(param), token);
        result = getInstance().readValue(datRpta, ResultClassEntity.class);

        List<GuiaResponse> pojos = mapper.convertValue(result.getData(), new TypeReference<List<GuiaResponse>>() { });
        System.out.println("guias consultada repository: "+pojos.size());
        for (GuiaResponse item:pojos) {
            result = integracionGuiaRepository.registrarGuia(item);
            idCab = idCab + result.getInformacion();
            idDet = idDet + result.getMessageExeption();
        }

        System.out.println("registrarGuia idCab: "+idCab);
        System.out.println("registrarGuia idDet: "+idDet);

        sincronizarMC("Guia",idCab, token);
        sincronizarMC("GuiaDetalle",idDet, token);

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
