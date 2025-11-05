package pe.gob.serfor.mcsniffs.repository;

import pe.gob.serfor.mcsniffs.entity.ResultEntity;

public interface InventarioCensoForestalRepository {
    ResultEntity eliminarInventarioCensoforestal(Integer idPlanManejo, String tipo, Integer idUsuario)throws Exception;
    ResultEntity eliminarInventarioCensoforestalDema(Integer idPlanManejo, String tipo, Integer idUsuario)throws Exception;
    ResultEntity consultarInventarioCensoforestalActivo(Integer idPlanManejo,String tipo)throws Exception;
    ResultEntity consultarInventarioCensoforestalActivoDema(Integer idPlanManejo,String tipo)throws Exception;
    ResultEntity listarEspecieInventarioCensoForestal(Integer idPlanManejo)throws Exception;
    ResultEntity listarEspecieSincronizado(Integer idPlanManejo)throws Exception;
}
