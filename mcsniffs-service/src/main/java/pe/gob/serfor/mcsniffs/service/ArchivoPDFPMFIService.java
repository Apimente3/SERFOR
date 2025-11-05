package pe.gob.serfor.mcsniffs.service;

import org.springframework.core.io.ByteArrayResource;
import pe.gob.serfor.mcsniffs.entity.Dto.reporte.PmficReporte;

public interface ArchivoPDFPMFIService {
    ByteArrayResource consolidadoPMFI_PDF(PmficReporte data, String token) throws Exception;


}
