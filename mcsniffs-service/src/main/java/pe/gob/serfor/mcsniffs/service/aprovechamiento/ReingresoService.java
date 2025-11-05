package pe.gob.serfor.mcsniffs.service.aprovechamiento;

import java.util.List;

import pe.gob.serfor.mcsniffs.entity.Dto.Aprovechamiento.ReingresoBandejaDto;
import pe.gob.serfor.mcsniffs.entity.Parametro.Page;
import pe.gob.serfor.mcsniffs.entity.Parametro.Pageable;

public interface ReingresoService {
    Pageable<List<ReingresoBandejaDto>> listarBandeja(Integer idPlanManejo,Integer idTipoPlan, Integer nroSolicitud, String codigoEstado,
            String ubigeos,String  nroDocumento, String perfil,String contratos, Page page) throws Exception;

}
