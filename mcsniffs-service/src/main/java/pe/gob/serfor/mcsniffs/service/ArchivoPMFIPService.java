package pe.gob.serfor.mcsniffs.service;

import org.springframework.core.io.ByteArrayResource;
import pe.gob.serfor.mcsniffs.entity.Dto.DescargarPGMF.DescargarPGMFDto;

public interface ArchivoPMFIPService {
    ByteArrayResource archivoConsolidadoPMFIP(DescargarPGMFDto obj, String token) throws Exception;

}
