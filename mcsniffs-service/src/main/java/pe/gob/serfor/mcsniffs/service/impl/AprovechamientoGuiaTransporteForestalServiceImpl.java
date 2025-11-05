package pe.gob.serfor.mcsniffs.service.impl;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import pe.gob.serfor.mcsniffs.entity.AprovechamientoGuiaTransporteForestalEntity;
import pe.gob.serfor.mcsniffs.entity.ResultClassEntity;
import pe.gob.serfor.mcsniffs.repository.AprovechamientoGuiaTransporteForestalRepository;
import pe.gob.serfor.mcsniffs.service.AprovechamientoGuiaTransporteForestalService;

@Service("AprovechamientoGuiaTransporteForestalService")
public class AprovechamientoGuiaTransporteForestalServiceImpl implements AprovechamientoGuiaTransporteForestalService {

    private static final Logger log = LogManager.getLogger(OrdenProduccionServiceImpl.class);
    @Autowired
    private AprovechamientoGuiaTransporteForestalRepository guiaTransporteForestalRepository;

 

    @Override
    public ResultClassEntity listarGuiaTransporteForestal(AprovechamientoGuiaTransporteForestalEntity param)throws Exception {
        return guiaTransporteForestalRepository.listarGuiaTransporteForestal(param);
    }
     
}
