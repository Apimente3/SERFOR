package pe.gob.serfor.mcsniffs.service;

import pe.gob.serfor.mcsniffs.entity.ResultClassEntity;
import pe.gob.serfor.mcsniffs.entity.TalaDetalleEntity;

public interface TalaDetalleService {
    ResultClassEntity listarTalaDetalle(TalaDetalleEntity obj) throws Exception;
}
