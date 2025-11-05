package pe.gob.serfor.mcsniffs.repository;

import pe.gob.serfor.mcsniffs.entity.AprovechamientoGuiaTransporteForestalEntity;
import pe.gob.serfor.mcsniffs.entity.ResultClassEntity;
   

public interface AprovechamientoGuiaTransporteForestalRepository {
    ResultClassEntity listarGuiaTransporteForestal(AprovechamientoGuiaTransporteForestalEntity param);
}
