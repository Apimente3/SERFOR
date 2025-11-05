package pe.gob.serfor.mcsniffs.service;

import pe.gob.serfor.mcsniffs.entity.AprovechamientoGuiaTransporteForestalEntity;
import pe.gob.serfor.mcsniffs.entity.ResultClassEntity;

public interface AprovechamientoGuiaTransporteForestalService {
    
    ResultClassEntity listarGuiaTransporteForestal(AprovechamientoGuiaTransporteForestalEntity param)throws Exception;
}
