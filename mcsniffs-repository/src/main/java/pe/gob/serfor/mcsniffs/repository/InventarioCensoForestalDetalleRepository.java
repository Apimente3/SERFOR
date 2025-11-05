package pe.gob.serfor.mcsniffs.repository;

import java.math.BigDecimal;
import java.util.List;

import pe.gob.serfor.mcsniffs.entity.Dto.InventarioCenso.*;
import pe.gob.serfor.mcsniffs.entity.InventarioCensoForestalDetalleEntity;
import pe.gob.serfor.mcsniffs.entity.InventarioCensoForestalEntity;
import pe.gob.serfor.mcsniffs.entity.ResultClassEntity;
import pe.gob.serfor.mcsniffs.entity.ResultEntity;

public interface InventarioCensoForestalDetalleRepository {
    ResultClassEntity listarEspeciesPorPlanManejo(Integer idPlanMAnejo, String tipoRegistro, String tipo) throws Exception;
    ResultEntity GuardarInvenCensoFore(InventarioCensoForestalEntity inventario) throws Exception;
    ResultEntity ListarInvenCensoFore(InventarioCensoForestalEntity inventario) throws Exception;

    ResultClassEntity listarEspeciesProtegerPorPlanManejo(Integer idPlanMAnejo, String tipoRegistro) throws Exception;
    ResultClassEntity listarEspeciesManejarPorPlanManejo(Integer idPlanMAnejo, String tipoRegistro) throws Exception;

    List<InventarioForestalAnexo3DTO> ListarInventarioForestalAnexo3(Integer idPlanManejo);
    List<InventarioForestalAnexo3DetalleDTO> ListarInventarioForestalAnexo3Detalle(Integer idPlanManejo, Integer idBloque, Integer idTipoBosque, BigDecimal areaTipobosque);
    List<InventarioForestalAnexo3DetalleDTO> ListarInventarioForestalPotencialPermisosDetalle(Integer idPlanManejo, Integer idBloque, Integer idTipoBosque);
    List<InventarioForestalAnexo3DetalleDTO> ListarInventarioForestalFustalConcesionDetalle(Integer idPlanManejo, Integer idBloque, Integer idTipoBosque, BigDecimal areaTipobosque);
    List<InventarioForestalAnexo3DetalleDTO> ListarInventarioForestalFustalPermisosDetalle(Integer idPlanManejo, Integer idBloque, Integer idTipoBosque);
    ResultEntity GuardarInventarioCensoForestalDetalle(InventarioCensoForestalDetalleEntity inventario) throws Exception;

    RecursosForestalesMaderablesDTO recursosForestalesMaderablesResumen(Integer idPlanManejo, String tipoGeometria);
    RecursosForestalesMaderablesDTO recursosForestalesMaderablesResumenSinParcela(Integer idPlanManejo, String tipoGeometria);
    List<RecursosForestalesMaderablesParcelaDTO> recursosForestalesMaderables(Integer idPlanManejo);
    List<RecursosForestalesMaderablesParcelaDTO> recursosForestalesMaderablesSinParcela(Integer idPlanManejo);
    List<RecursosForestalesMaderablesParcelaDetalleDTO> recursosForestalesMaderablesDetalle(Integer idPlanManejo,String idParcela, BigDecimal areaParcela);
    List<PotencialMaderableValoresPromedioDTO> potencialMaderableValoresPromedio(Integer idPlanManejo);
    List<PotencialMaderableValoresPromedioDetalleDTO> potencialMaderableValoresPromedioDetalle(Integer idPlanManejo,Integer idTipoBosque, BigDecimal areaTipobosque);
    List<PotencialMaderableValoresPromedioDetalleDTO> fustalMaderableValoresPromedioDetalle(Integer idPlanManejo,Integer idTipoBosque, BigDecimal areaTipobosque);
    List<PotencialMaderableValoresPromedioDetalleDTO> resultadosMaderableValoresPromedioDetalle(Integer idPlanManejo,Integer idTipoBosque, BigDecimal areaTipobosque, String categoria);
    List<InventarioEspeciesAbundantesDTO> inventarioEspeciesAbundantes(Integer idPlanManejo, String categoria);
    List<VolumenCortaDTO> volumenCorta(Integer idPlanManejo);
    List<VolumenCortaDetalleDTO> volumenCortaDetalle(Integer idPlanManejo);

    Integer inventarioCensoCalcular(Integer idPlaManejo,Integer idInventarioCenso);

    ResultEntity GuardarInventarioCensoForestalDetalleType(List<InventarioCensoForestalDetalleEntity> inventario, Integer idPlanManejo) throws Exception;
    ResultEntity GuardarInventarioCensoForestalDetallePOType(List<InventarioCensoForestalDetalleEntity> censo, Integer idPlanManejo) throws Exception;
    Integer registrarGeometriaEspecie(Integer idPlanManejo);

    ResultEntity listarIventarioCensoAprovechamientoDetalle(Integer idPlanManejo, String tipoRegistro) throws Exception;

    ResultEntity guardarIventarioCensoAprovechamientoDetalle(InventarioCensoAprovechamientoDetalleDto inventario) throws Exception;

    ResultEntity GuardarInventarioCensoForestalDetalleTypeNM(List<InventarioCensoForestalDetalleEntity> inventarios, Integer idPlanManejo) throws Exception;
    List<InventarioCensoForestalDetalleEntity> listarInventarioCensoForestalDetalle(Integer idInventarioCensoForestal);

}
