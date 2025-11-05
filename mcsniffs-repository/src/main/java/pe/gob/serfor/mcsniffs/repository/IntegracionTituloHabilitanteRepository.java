package pe.gob.serfor.mcsniffs.repository;

import pe.gob.serfor.mcsniffs.dto.integracion.*;
import pe.gob.serfor.mcsniffs.entity.Dto.TituloHabilitante.TituloHabilitanteDTO;
import pe.gob.serfor.mcsniffs.entity.ResultClassEntity;
import pe.gob.serfor.mcsniffs.entity.TituloHabilitanteEntity;

import java.util.List;

public interface IntegracionTituloHabilitanteRepository {

    List<TitularResponse> listarTituloHabilitante(FiltroTituloHabilitante param) throws Exception ;
    List<PlanManejoResponse> listarPlanManejo(FiltroPlanManejo param) throws Exception ;
    List<CensoForestalResponse> listarPlanManejoCensoForestal(FiltroPlanManejo param) throws Exception ;

}
