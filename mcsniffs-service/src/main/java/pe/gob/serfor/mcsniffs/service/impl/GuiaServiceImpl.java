package pe.gob.serfor.mcsniffs.service.impl;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import pe.gob.serfor.mcsniffs.dto.guia.GuiaRequest;
import pe.gob.serfor.mcsniffs.entity.ResultClassEntity;
import pe.gob.serfor.mcsniffs.repository.GuiaRepository;
import pe.gob.serfor.mcsniffs.service.GuiaService;

@Service
public class GuiaServiceImpl implements GuiaService {
    private static final Logger log = LogManager.getLogger(GuiaServiceImpl.class);

    @Autowired
    GuiaRepository guiaRepository;

    @Override
    public ResultClassEntity consultarGuias(GuiaRequest guiaRequest) throws Exception {
        ResultClassEntity result = new ResultClassEntity();

        result.setData(guiaRepository.consultarGuias( guiaRequest));
        result.setSuccess(true);
        result.setMessage("Se lista la información guias correctamente.");
        return result;
    }


}
