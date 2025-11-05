package pe.gob.serfor.mcsniffs.repository;

import pe.gob.serfor.mcsniffs.entity.RegenteEntity;

public interface RegenteRepository {
    Boolean actualizarRegentePersona(RegenteEntity param) throws Exception;
}
