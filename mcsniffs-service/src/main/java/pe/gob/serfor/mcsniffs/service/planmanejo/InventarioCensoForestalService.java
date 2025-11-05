package pe.gob.serfor.mcsniffs.service.planmanejo;

import org.springframework.web.multipart.MultipartFile;

import java.util.List;

import pe.gob.serfor.mcsniffs.dto.planmanejo.*;
import pe.gob.serfor.mcsniffs.entity.ProteccionUmfEntity;
import pe.gob.serfor.mcsniffs.entity.ResultClassEntity;

public interface InventarioCensoForestalService {
	ResultClassEntity validarData(InventarioCensoForestalValidarRequest dto);
	ResultClassEntity importar(MultipartFile file, EspacialRequest dto) ;
	ResultClassEntity validarImportar(MultipartFile file, EspacialRequest dto,InventarioCensoForestalValidarRequest validacionDto) ;
	ResultClassEntity importarDema(MultipartFile file, EspacialRequest dto, String tipodocumento, String codigoruta, String codigotipo ) ;
	ResultClassEntity encontrarPor(InventarioCensoForestalQueryRequest dto);
	ResultClassEntity validarDataDema(InventarioCensoForestalValidarRequest dto);
	ResultClassEntity encontrarDataPor(InventarioCensoForestalQueryRequest dto);

	ResultClassEntity cargaCensoExcelNOMAD(MultipartFile file, EspacialRequest dto, String tipodocumento, String codigoruta, String codigotipo, String tipoPlan ) ;

	ResultClassEntity cargaCensoExcel(MultipartFile file, EspacialRequest dto, String tipodocumento, String codigoruta, String codigotipo, String tipoPlan, String token  ) ;

	ResultClassEntity listarAprovechamientoForestal(Integer idPlanManejo) throws Exception ;

	ResultClassEntity importarExcelDema(MultipartFile file, EspacialRequest dto, String tipodocumento, String codigoruta, String codigotipo, String tipoPlan, String token  ) ;

	ResultClassEntity importarCensoExcelPMFI(MultipartFile file, EspacialRequest dto, String tipodocumento, String codigoruta, String codigotipo, String tipoPlan, String token  ) ;

	ResultClassEntity<?> actualizarObservacion(List<InventarioCensoForestalObervacionRequest> dto);

	// FORMULARUI PMFI
	ResultClassEntity validarImportarPMFI(MultipartFile file, EspacialRequest dto,InventarioCensoForestalValidarRequest validacionDto) ;

	ResultClassEntity<List<EspecieAgrupadaResponse>> listarcensoinventarioresultado(Integer idPlanManejo);

	ResultClassEntity<InventarioCensoForestalRptResponse> listarcensoinventarioresumen(Integer idPlanManejo);

	ResultClassEntity<InventarioCensoForestalInvRptResponse> listarcensoinventarioespecie(Integer idPlanManejo);
}
