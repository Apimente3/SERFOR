package pe.gob.serfor.mcsniffs.service.impl;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import pe.gob.serfor.mcsniffs.dto.integracion.*;
import pe.gob.serfor.mcsniffs.entity.ResultClassEntity;
import pe.gob.serfor.mcsniffs.repository.IntegracionTituloHabilitanteRepository;
import pe.gob.serfor.mcsniffs.service.IntegracionTituloHabilitanteService;
import pe.gob.serfor.mcsniffs.service.util.ClientRest;

import java.util.List;
@Service
public class IntegracionTituloHabilitanteServiceImpl implements IntegracionTituloHabilitanteService {

    @Autowired
    IntegracionTituloHabilitanteRepository integracionTituloHabilitanteRepository;

    private static ObjectMapper mapper;
    private static ObjectMapper getInstance() {
        if (mapper == null) {
            mapper = new ObjectMapper();
        }

        return mapper;
    }


    @Override
    public ResultClassEntity listarTituloHabilitante(FiltroTituloHabilitante param) throws Exception {
        ResultClassEntity result = new ResultClassEntity();

        result.setData(integracionTituloHabilitanteRepository.listarTituloHabilitante(param));
        result.setSuccess(true);
        result.setMessage("Se lista la información TH correctamente.");

        return result;
    }

    @Override
    public ResultClassEntity listarPlanManejo(FiltroPlanManejo param) throws Exception {
        ResultClassEntity result = new ResultClassEntity();

        result.setData(integracionTituloHabilitanteRepository.listarPlanManejo(param));
        result.setSuccess(true);
        result.setMessage("Se lista la información PlanManejo correctamente.");

        return result;
    }

    @Override
    public ResultClassEntity listarPlanManejoCensoForestal(FiltroPlanManejo param) throws Exception {
        ResultClassEntity result = new ResultClassEntity();

        result.setData(integracionTituloHabilitanteRepository.listarPlanManejoCensoForestal(param));
        result.setSuccess(true);
        result.setMessage("Se lista la información PlanManejoCensoForestal correctamente.");

        return result;
    }


}
