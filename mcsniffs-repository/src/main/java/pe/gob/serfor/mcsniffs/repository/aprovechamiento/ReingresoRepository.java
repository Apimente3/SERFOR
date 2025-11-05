package pe.gob.serfor.mcsniffs.repository.aprovechamiento;

import java.util.List;

import pe.gob.serfor.mcsniffs.entity.Dto.Aprovechamiento.ReingresoBandejaDto;
import pe.gob.serfor.mcsniffs.entity.Parametro.Page;
import pe.gob.serfor.mcsniffs.entity.Parametro.Pageable;

public interface ReingresoRepository {

    Pageable<List<ReingresoBandejaDto>> listarBandeja(Integer idPlanManejo, Integer idTipoPlan,Integer nroSolicitud,
    String codigoEstado,  String ubigeos,String nroDocumento,String contratos,Page p) throws Exception;

}
