package pe.gob.serfor.mcsniffs.repository;

import pe.gob.serfor.mcsniffs.entity.*;

public interface OtorgamientoRepository {
   ResultClassEntity listarPorFiltroOtorgamiento(ContratoEntity obj) throws Exception;
}
