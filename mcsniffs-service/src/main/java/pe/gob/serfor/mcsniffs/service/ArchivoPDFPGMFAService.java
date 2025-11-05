package pe.gob.serfor.mcsniffs.service;

import org.springframework.core.io.ByteArrayResource;

public interface ArchivoPDFPGMFAService {

    ByteArrayResource consolidadoPGMFA_PDF(Integer idPlanManejo, String token) throws Exception;

}
