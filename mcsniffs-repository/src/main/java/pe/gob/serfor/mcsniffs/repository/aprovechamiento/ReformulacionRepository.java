package pe.gob.serfor.mcsniffs.repository.aprovechamiento;

import java.util.List;

import pe.gob.serfor.mcsniffs.entity.PlanManejoEntity;
import pe.gob.serfor.mcsniffs.entity.ResultClassEntity;
import pe.gob.serfor.mcsniffs.entity.Dto.Aprovechamiento.ReformulacionBandejaDto;
import pe.gob.serfor.mcsniffs.entity.Parametro.Page;
import pe.gob.serfor.mcsniffs.entity.Parametro.Pageable;

public interface ReformulacionRepository {

    ResultClassEntity listarContratoReformulacion(String documento,String idTipoPlan);

    ResultClassEntity listarPlanManejoReformulacion(Integer idContrato,String codigoTipoPlan);

    ResultClassEntity validarVigenciaContratoReformulacion(Integer idContrato,Integer idPlanManejo);

    Pageable<List<ReformulacionBandejaDto>> listarBandeja(Integer idPlanManejo, Integer nroSolicitud,String codigoEstado, 
    Integer  idTipoPlan, String codigoTipoPlan,String nroDocumento,
    Page p) throws Exception;

    Pageable<List<ReformulacionBandejaDto>> listarBandejaEval(Integer idPlanManejo, Integer nroSolicitud,String codigoEstado,String tipoTH,
                                                          String ubigeos,Page p) throws Exception;

    ResultClassEntity registrarPlanManejoReformulacion(PlanManejoEntity planManejoEntity) throws Exception;

    ResultClassEntity reformularPlanManejo(PlanManejoEntity planManejoEntity) throws Exception;
    
}
