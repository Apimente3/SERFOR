package pe.gob.serfor.mcsniffs.service;

import pe.gob.serfor.mcsniffs.entity.ContratoEntity;
import pe.gob.serfor.mcsniffs.entity.OtorgamientoEntity;
import pe.gob.serfor.mcsniffs.entity.ResultClassEntity;

public interface OtorgamientoService {
    ResultClassEntity listarPorFiltroOtorgamiento(ContratoEntity obj) throws Exception;
}
