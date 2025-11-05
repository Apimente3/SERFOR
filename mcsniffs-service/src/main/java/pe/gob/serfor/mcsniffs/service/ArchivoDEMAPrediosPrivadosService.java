package pe.gob.serfor.mcsniffs.service;

import org.springframework.core.io.ByteArrayResource;

public interface ArchivoDEMAPrediosPrivadosService {
    ByteArrayResource archivoConsolidadoDEMA_PP(Integer idPlanManejo, String token) throws Exception;

}
