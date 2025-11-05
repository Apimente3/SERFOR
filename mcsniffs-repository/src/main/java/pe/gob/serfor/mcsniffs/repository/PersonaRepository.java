package pe.gob.serfor.mcsniffs.repository;

import pe.gob.serfor.mcsniffs.entity.Dto.Persona.PersonaDTO;
import pe.gob.serfor.mcsniffs.entity.PersonaEntity;
import pe.gob.serfor.mcsniffs.entity.ResultClassEntity;

public interface PersonaRepository {
    Integer registrarPersona(PersonaEntity item) throws Exception;
    PersonaEntity ObtnerPersonaPorNumDocumento(String numDocumento) throws Exception;
    ResultClassEntity obtenerPorDocumento(String tipoDocumento, String numeroDocumento);
    ResultClassEntity obtenerPorId(Integer id);
    ResultClassEntity insertar(PersonaDTO personaDTO);
}
