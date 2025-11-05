package pe.gob.serfor.mcsniffs.service;

import org.springframework.web.multipart.MultipartFile;

import pe.gob.serfor.mcsniffs.dto.planmanejo.EspacialRequest;
import pe.gob.serfor.mcsniffs.dto.planmanejo.InventarioCensoForestalValidarRequest;
import pe.gob.serfor.mcsniffs.entity.Dto.InventarioCenso.InventarioCensoAprovechamientoDetalleDto;
import pe.gob.serfor.mcsniffs.entity.InventarioCensoForestalEntity;
import pe.gob.serfor.mcsniffs.entity.ResultClassEntity;
import pe.gob.serfor.mcsniffs.entity.ResultEntity;

public interface InventarioCensoForestalDetalleService {

    ResultClassEntity listarEspeciesProtegerPorPlanManejo(Integer idPlanManejo,String tipoRegistro) throws Exception;
    ResultClassEntity listarEspeciesManejarPorPlanManejo(Integer idPlanManejo,String tipoRegistro) throws Exception;
    ResultClassEntity listarEspeciesPorPlanManejo(Integer idPlanManejo,String tipoRegistro,String tipo) throws Exception;
    ResultEntity GuardarInvenCensoFore(InventarioCensoForestalEntity inventario) throws Exception;
    ResultEntity ListarInvenCensoFore(InventarioCensoForestalEntity inventario) throws Exception;

    ResultEntity GuardarInventarioCensoForestalDetalle(MultipartFile file, Integer idPlanManejo, Integer idUsuario, InventarioCensoForestalValidarRequest validacionesDto, String tipoPlan) throws Exception;
    ResultEntity guardarInventarioCensoForestalDetalleNuevo(MultipartFile file, Integer idPlanManejo, Integer idUsuario, InventarioCensoForestalValidarRequest validacionesDto, String tipoPlan) throws Exception;
    ResultEntity guardarInventarioCensoForestalDetalleCNCC(MultipartFile file, Integer idPlanManejo, Integer idUsuario, String tipoPlan,InventarioCensoForestalValidarRequest validacionesDto) throws Exception;

    ResultEntity GuardarInventarioCensoForestalDetallePO(MultipartFile file, EspacialRequest item) throws Exception;

    ResultEntity ListarInventarioForestalAnexo3(Integer idPlanManejo) throws Exception;
    ResultEntity ListarInventarioForestalPotencialPermisos(Integer idPlanManejo) throws Exception;
    ResultEntity ListarInventarioForestalFustalPermisos(Integer idPlanManejo) throws Exception;
    ResultEntity ListarInventarioForestalFustalConcesion(Integer idPlanManejo) throws Exception;
    ResultEntity recursosForestalesMaderables(Integer idPlanManejo, String tipoGeometria,String tipoPlan) throws Exception;

    ResultEntity resultadosPotencialMaderable(Integer idPlanManejo, String typeModule) throws Exception;
    ResultEntity resultadosFustalMaderable(Integer idPlanManejo, String typeModule) throws Exception;
    ResultEntity resultadosRecursosMaderables(Integer idPlanManejo, String categoria) throws Exception;
    //ResultEntity resultadosPotencialMaderablePermisos(Integer idPlanManejo) throws Exception;
    //ResultEntity resultadosFustalMaderablePermisos(Integer idPlanManejo) throws Exception;
    ResultEntity resultadosEspeciesAbundantes(Integer idPlanManejo,String categoria) throws Exception;

    ResultEntity resultadosVolumenCorta(Integer idPlanManejo) throws Exception;

    ResultEntity eliminarInventarioCensoforestal(Integer idPlanManejo,String tipo,Integer idUsuario)throws Exception;
    ResultEntity eliminarInventarioCensoforestalDema(Integer idPlanManejo,String tipo,Integer idUsuario)throws Exception;
    ResultEntity consultarInventarioCensoforestalActivo(Integer idPlanManejo,String tipo)throws Exception;
    ResultEntity consultarInventarioCensoforestalActivoDema(Integer idPlanManejo,String tipo)throws Exception;
    ResultEntity listarEspecieInventarioCensoForestal(Integer idPlanManejo)throws Exception;
    ResultEntity GuardarInventarioPmfiCensoForestalDetalle(MultipartFile file, Integer idPlanManejo,
                                                    	Integer idUsuario, InventarioCensoForestalValidarRequest validacionesDto) throws Exception;
    ResultEntity guardarInventarioCensoForestalDetallePMFI(MultipartFile file, Integer idPlanManejo, Integer idUsuario) throws Exception;
    ResultEntity listarIventarioCensoAprovechamientoDetalle(Integer idPlanManejo, String tipoRegistro) throws Exception;
    ResultEntity guardarIventarioCensoAprovechamientoDetalle(InventarioCensoAprovechamientoDetalleDto inventario) throws Exception ;
    ResultEntity GuardarInventarioPmfiCensoForestalDetalleNm(MultipartFile file, Integer idPlanManejo,Integer idUsuario) throws Exception;
    ResultEntity GuardarCensoPmfiCensoForestalDetalleNm(MultipartFile file, Integer idPlanManejo,Integer idUsuario, String tipoPlan) throws Exception;
    ResultEntity listarInventario(Integer idPlanManejo, String tipo) throws Exception;
    ResultEntity listarEspecieSincronizado(Integer idPlanManejo)throws Exception;

    ResultEntity guardarInventarioCensoForestalDetallePMFI(MultipartFile file, Integer idPlanManejo, Integer idUsuario, InventarioCensoForestalValidarRequest validacionesDto, String tipoPlan) throws Exception;
}
