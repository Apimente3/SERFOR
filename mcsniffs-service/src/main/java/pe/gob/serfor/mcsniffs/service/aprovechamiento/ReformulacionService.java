package pe.gob.serfor.mcsniffs.service.aprovechamiento;

import java.util.List;

import pe.gob.serfor.mcsniffs.entity.PlanManejoEntity;
import pe.gob.serfor.mcsniffs.entity.ResultClassEntity;
import pe.gob.serfor.mcsniffs.entity.Dto.Aprovechamiento.ReformulacionBandejaDto;
import pe.gob.serfor.mcsniffs.entity.Parametro.Page;
import pe.gob.serfor.mcsniffs.entity.Parametro.Pageable;

public interface ReformulacionService {

    ResultClassEntity listarContratoReformulacion(String documento,String idTipoPlan);

    ResultClassEntity listarPlanManejoReformulacion(Integer idContrato,String codigoTipoPlan);

    ResultClassEntity validarVigenciaContratoReformulacion(Integer idContrato,Integer idPlanManejo);

    
    Pageable<List<ReformulacionBandejaDto>> listarBandeja(Integer idPlanManejo, Integer nroSolicitud, String codigoEstado,
    Integer  idTipoPlan, String codigoTipoPlan,String nroDocumento,
    Page page) throws Exception;

    Pageable<List<ReformulacionBandejaDto>> listarBandejaEval(Integer idPlanManejo, Integer nroSolicitud, String codigoEstado,String tipoTH,
                                                          String ubigeos, Page page,String token) throws Exception;

    ResultClassEntity<PlanManejoEntity> registrarPlanManejoReformulacion(PlanManejoEntity planManejoEntity)
            throws Exception;

    ResultClassEntity<PlanManejoEntity> reformularPlanManejo(PlanManejoEntity planManejoEntity)
            throws Exception;
                  

}
