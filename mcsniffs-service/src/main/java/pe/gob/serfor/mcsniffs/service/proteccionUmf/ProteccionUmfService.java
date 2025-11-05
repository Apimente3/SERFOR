package pe.gob.serfor.mcsniffs.service.proteccionUmf;

import pe.gob.serfor.mcsniffs.dto.planmanejo.InfraestructuraResponse;
import pe.gob.serfor.mcsniffs.entity.FeriadoEntity;
import pe.gob.serfor.mcsniffs.entity.ProteccionUmfEntity;
import pe.gob.serfor.mcsniffs.entity.ResultClassEntity;

import java.util.List;

public interface ProteccionUmfService {

    ResultClassEntity insertarProteccionUfm(List<ProteccionUmfEntity> proteccionUmfEntity) throws Exception;

    ResultClassEntity updateProteccionUfm(ProteccionUmfEntity proteccionUmfEntity) throws Exception;

    ResultClassEntity<ProteccionUmfEntity> listarProteccionUfm(Integer idPlanManejo);
}
