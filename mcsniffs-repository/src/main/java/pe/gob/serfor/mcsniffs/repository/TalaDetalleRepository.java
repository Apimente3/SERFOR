package pe.gob.serfor.mcsniffs.repository;

import pe.gob.serfor.mcsniffs.entity.ResultClassEntity;
import pe.gob.serfor.mcsniffs.entity.TalaDetalleEntity;

public interface TalaDetalleRepository {
    ResultClassEntity listarTalaDetalle(TalaDetalleEntity obj);
}
