package pe.gob.serfor.mcsniffs.service;

import pe.gob.serfor.mcsniffs.dto.integracion.FiltroPlanManejo;
import pe.gob.serfor.mcsniffs.dto.integracion.FiltroTituloHabilitante;
import pe.gob.serfor.mcsniffs.entity.ResultClassEntity;
import pe.gob.serfor.mcsniffs.entity.TituloHabilitanteEntity;

import java.util.List;

public interface IntegracionTituloHabilitanteService {

    ResultClassEntity listarTituloHabilitante(FiltroTituloHabilitante param) throws Exception ;
    ResultClassEntity listarPlanManejo(FiltroPlanManejo param) throws Exception ;
    ResultClassEntity listarPlanManejoCensoForestal(FiltroPlanManejo param) throws Exception ;

}
