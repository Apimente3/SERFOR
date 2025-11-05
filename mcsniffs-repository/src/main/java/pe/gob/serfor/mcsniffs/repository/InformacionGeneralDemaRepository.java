package pe.gob.serfor.mcsniffs.repository;

import java.util.List;

import pe.gob.serfor.mcsniffs.entity.InformacionGeneralDetalle;
import pe.gob.serfor.mcsniffs.entity.ResultClassEntity;
import pe.gob.serfor.mcsniffs.entity.ResultEntity;


public interface InformacionGeneralDemaRepository {
    //ResultClassEntity registrarInformacionGeneralDema(InformacionGeneralDEMAEntity obj);
    //ResultClassEntity actualizarInformacionGeneralDema(InformacionGeneralDEMAEntity obj);
    //ResultEntity<InformacionGeneralDEMAEntity>listarInformacionGeneralDema(InformacionGeneralDEMAEntity filtro);
    ResultClassEntity registrarInformacionGeneralDetalle(InformacionGeneralDetalle obj);
    ResultClassEntity actualizarInformacionGeneralDetalle(InformacionGeneralDetalle obj);
    ResultEntity<InformacionGeneralDetalle>listarInformacionGeneralDetalle(Integer IdInformacionGeneral);
    //ResultClassEntity listarPorFiltroInformacionGeneral(String nroDocumento, String nroRucEmpresa, String codTipoPlan, Integer idPlanManejo) throws Exception;

    //Integer registrarInformacionGeneralPMFI(InformacionGeneralPMFIDTO obj);
    Boolean registrarInformacionGeneralDetallePMFI(InformacionGeneralDetalle obj);
    //Boolean actualizarInformacionGeneralPMFI(InformacionGeneralPMFIDTO obj);
    Boolean actualizarInformacionGeneralDetallePMFI(InformacionGeneralDetalle obj);
    //List<InformacionGeneralPMFIDTO>listarInformacionGeneralPMFI(InformacionGeneralPMFIDTO filtro);
    List<InformacionGeneralDetalle>listarInformacionGeneralDetallePMFI(Integer IdInformacionGeneral);

    //InformacionGeneralPOCCDto obtenerInformacionGeneralPOCC(ListarInformacionGeneralPOCCRequest filtro);
    //ResultClassEntity actualizarInformacionGeneralRegente(InformacionGeneralDEMAEntity obj);
}
