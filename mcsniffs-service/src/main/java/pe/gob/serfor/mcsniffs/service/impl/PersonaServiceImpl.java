package pe.gob.serfor.mcsniffs.service.impl;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import pe.gob.serfor.mcsniffs.entity.Dto.Persona.PersonaDTO;
import pe.gob.serfor.mcsniffs.entity.ResultClassEntity;
import pe.gob.serfor.mcsniffs.repository.PersonaRepository;
import pe.gob.serfor.mcsniffs.service.PersonaService;

@Service
public class PersonaServiceImpl implements PersonaService {

    @Autowired
    PersonaRepository personaRepository;
    @Override
    public ResultClassEntity obtenerPorDocumento(String tipoDocumento, String numeroDocumento) {
        return personaRepository.obtenerPorDocumento(tipoDocumento,numeroDocumento);
    }

    @Override
    public ResultClassEntity obtenerPorId(Integer id) {
        return personaRepository.obtenerPorId(id);
    }

    @Override
    public ResultClassEntity insertar(PersonaDTO personaDTO) {
        return personaRepository.insertar(personaDTO);
    }
}
