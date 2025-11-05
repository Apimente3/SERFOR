package pe.gob.serfor.mcsniffs.service;

import pe.gob.serfor.mcsniffs.entity.Dto.Persona.PersonaDTO;
import pe.gob.serfor.mcsniffs.entity.ResultClassEntity;

public interface PersonaService {
    ResultClassEntity obtenerPorDocumento(String tipoDocumento, String numeroDocumento);
    ResultClassEntity obtenerPorId(Integer id);
    ResultClassEntity insertar(PersonaDTO personaDTO);
}
