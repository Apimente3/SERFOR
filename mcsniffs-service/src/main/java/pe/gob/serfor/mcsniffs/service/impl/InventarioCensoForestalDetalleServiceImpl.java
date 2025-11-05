package pe.gob.serfor.mcsniffs.service.impl;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.locationtech.jts.geom.CoordinateXY;
import org.locationtech.jts.geom.Geometry;
import org.locationtech.jts.geom.GeometryFactory;
import org.locationtech.jts.geom.MultiPoint;
import org.locationtech.jts.geom.Point;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.TransactionDefinition;
import org.springframework.transaction.TransactionStatus;
import org.springframework.transaction.support.DefaultTransactionDefinition;
import org.springframework.web.multipart.MultipartFile;

import pe.gob.serfor.mcsniffs.dto.planmanejo.InventarioCensoForestalValidarRequest;
import pe.gob.serfor.mcsniffs.entity.*;
import pe.gob.serfor.mcsniffs.entity.Dto.InventarioCenso.*;
import pe.gob.serfor.mcsniffs.entity.Dto.PlanManejo.PlanManejoGeometriaDivisionAdmResponse;
import pe.gob.serfor.mcsniffs.entity.Dto.PlanManejo.PlanManejoGeometriaTipoBosqueDto;
import pe.gob.serfor.mcsniffs.entity.espacial.GeometriaEntity;
import pe.gob.serfor.mcsniffs.entity.planmanejo.DocumentoDetalleEntity;
import pe.gob.serfor.mcsniffs.entity.planmanejo.InventarioForestalEntity;
import pe.gob.serfor.mcsniffs.entity.planmanejo.PlanManejoGeometriaEntity;
import pe.gob.serfor.mcsniffs.entity.tipo.PropertyMap;
import pe.gob.serfor.mcsniffs.entity.util.spatial.Projector;
import pe.gob.serfor.mcsniffs.dto.planmanejo.EspacialRequest;
import pe.gob.serfor.mcsniffs.repository.InventarioCensoForestalDetalleRepository;
import pe.gob.serfor.mcsniffs.repository.InventarioCensoForestalRepository;
import pe.gob.serfor.mcsniffs.repository.planmanejo.PlanManejoGeometriaRepository;
import pe.gob.serfor.mcsniffs.repository.util.File_Util;
import pe.gob.serfor.mcsniffs.service.ArchivoService;
import pe.gob.serfor.mcsniffs.service.InventarioCensoForestalDetalleService;
import pe.gob.serfor.mcsniffs.service.planmanejo.impl.PlanManejoGeometriaServiceImpl;

import javax.persistence.QueryTimeoutException;

@Service
public class InventarioCensoForestalDetalleServiceImpl extends BaseService
		implements InventarioCensoForestalDetalleService {
	private static final Logger log = LogManager.getLogger(InventarioCensoForestalDetalleServiceImpl.class);
	@Autowired
	InventarioCensoForestalDetalleRepository inventarioCensoForestalDetalleRepository;
	@Autowired
	InventarioCensoForestalRepository inventarioCensoForestalRepository;

	@Autowired
	private ArchivoService archivoService;

	@Autowired
	PlanManejoGeometriaRepository repositorioPlanManejo;

	@Autowired
	private pe.gob.serfor.mcsniffs.repository.planmanejo.InventarioCensoForestalRepository repositorio2;

	@Autowired
	private PlanManejoGeometriaServiceImpl planManejoGeometriaServiceImpl;

	@Autowired
	pe.gob.serfor.mcsniffs.repository.PlanManejoGeometriaRepository repositorioPlanManejoGeometria;

	@Override
	public ResultClassEntity listarEspeciesPorPlanManejo(Integer idPlanManejo, String tipoRegistro, String tipo)
			throws Exception {
		return inventarioCensoForestalDetalleRepository.listarEspeciesPorPlanManejo(idPlanManejo, tipoRegistro, tipo);
	}

	@Override
	public ResultEntity GuardarInvenCensoFore(InventarioCensoForestalEntity inventario) throws Exception {
		return inventarioCensoForestalDetalleRepository.GuardarInvenCensoFore(inventario);
	}

	@Override
	public ResultEntity ListarInvenCensoFore(InventarioCensoForestalEntity inventario) throws Exception {
		return inventarioCensoForestalDetalleRepository.ListarInvenCensoFore(inventario);
	}

	@Override
	public ResultEntity ListarInventarioForestalAnexo3(Integer idPlanManejo) throws Exception {
		ResultEntity result = new ResultEntity();

		BigDecimal sumaTotalAreaVP = BigDecimal.valueOf(0);
		BigDecimal sumaTotalTipoBosqueVP = BigDecimal.valueOf(0);
		// this.bloquesVP = ''
		BigDecimal sumaTotalArea = BigDecimal.valueOf(0);
		BigDecimal sumaTotalTipoBosque = BigDecimal.valueOf(0);
		// let bloques:any = [];

		BigDecimal sumaTotalN20a30VP = BigDecimal.valueOf(0);
		BigDecimal sumaTotalN30a40VP = BigDecimal.valueOf(0);
		BigDecimal sumaTotalN40a50VP = BigDecimal.valueOf(0);
		BigDecimal sumaTotalN50a60VP = BigDecimal.valueOf(0);
		BigDecimal sumaTotalN60a70VP = BigDecimal.valueOf(0);
		BigDecimal sumaTotalN70amasVP = BigDecimal.valueOf(0);
		BigDecimal sumaTotalAB20a30VP = BigDecimal.valueOf(0);
		BigDecimal sumaTotalAB30a40VP = BigDecimal.valueOf(0);
		BigDecimal sumaTotalAB40a50VP = BigDecimal.valueOf(0);
		BigDecimal sumaTotalAB50a60VP = BigDecimal.valueOf(0);
		BigDecimal sumaTotalAB60a70VP = BigDecimal.valueOf(0);
		BigDecimal sumaTotalAB70amasVP = BigDecimal.valueOf(0);
		BigDecimal sumaTotalV20a30VP = BigDecimal.valueOf(0);
		BigDecimal sumaTotalV30a40VP = BigDecimal.valueOf(0);
		BigDecimal sumaTotalV40a50VP = BigDecimal.valueOf(0);
		BigDecimal sumaTotalV50a60VP = BigDecimal.valueOf(0);
		BigDecimal sumaTotalV60a70VP = BigDecimal.valueOf(0);
		BigDecimal sumaTotalV70amasVP = BigDecimal.valueOf(0);

		BigDecimal sumaTotalNHAVP = BigDecimal.valueOf(0);
		BigDecimal sumaTotalABHAVP = BigDecimal.valueOf(0);
		BigDecimal sumaTotalVHAVP = BigDecimal.valueOf(0);
		BigDecimal sumaTotalNTipoBosqueVP = BigDecimal.valueOf(0);
		BigDecimal sumaTotalABTipoBosqueVP = BigDecimal.valueOf(0);
		BigDecimal sumaTotalVTipoBosqueVP = BigDecimal.valueOf(0);

		List<InventarioForestalAnexo3DTO> lstInventarioForestalAnexo3 = inventarioCensoForestalDetalleRepository
				.ListarInventarioForestalAnexo3(idPlanManejo);

		// APF INVOCAMOS A PLAN MANEJO GEOMETRIA PARA OBTENER EL AREA PRODUCCION
		// FORESTAL
		ResultClassEntity resultado = new ResultClassEntity();// listarTipoBosquePorBQyCatOrden
		PlanManejoGeometriaTipoBosqueDto dto = new PlanManejoGeometriaTipoBosqueDto();

		dto.setIdPlanManejo(idPlanManejo);
		if (lstInventarioForestalAnexo3.get(0).getTxBloque().equals("UMF")) {
			dto.setCodigoTipoGeometria("TPPARC");
		} else {
			dto.setCodigoTipoGeometria("TPQUIN");
		}

		resultado = planManejoGeometriaServiceImpl.listarTipoBosquePorBQyCatOrden(dto);
		List<PlanManejoGeometriaDivisionAdmResponse> listaDivisionAdminintrativa = new ArrayList<>();
		listaDivisionAdminintrativa = (List<PlanManejoGeometriaDivisionAdmResponse>) resultado.getData();
		// System.out.println("listaDivisionAdminintrativa.size() ANEXO 3
		// "+listaDivisionAdminintrativa.size());

		// System.out.println("lstInventarioForestalAnexo3:
		// "+lstInventarioForestalAnexo3.size());
		// InventarioForestalAnexo3DTO inventarioForestalAnexo3 = new
		// InventarioForestalAnexo3DTO();
		for (InventarioForestalAnexo3DTO invd : lstInventarioForestalAnexo3) {
			BigDecimal totalTipoBosque = BigDecimal.ZERO;
			for (PlanManejoGeometriaDivisionAdmResponse da : listaDivisionAdminintrativa) {
				// AFP SIN BLOQUES QUINQUENALES
				if (lstInventarioForestalAnexo3.get(0).getTxBloque().equals("UMF")) {
					// if(invd.getNombreBloque().equals(da.getNombre())){
					for (TipoBosqueEntity tb : da.getTipoBosque()) {
						if (tb.getDescripcion().equals(invd.getTxTipoBosque())) {
							totalTipoBosque = totalTipoBosque
									.add(BigDecimal.valueOf(tb.getArea()).divide(BigDecimal.valueOf(10000)));
						}
					}
					// }
					// AFP CON BLOQUES QUINQUENALES
				} else {
					if (invd.getNombreBloque().equals(da.getNombre())) {
						for (TipoBosqueEntity tb : da.getTipoBosque()) {
							if (tb.getDescripcion().equals(invd.getTxTipoBosque())) {
								totalTipoBosque = totalTipoBosque
										.add(BigDecimal.valueOf(tb.getArea()).divide(BigDecimal.valueOf(10000)));
							}
						}
					}
				}

			}
			invd.setAreaTipoBosque(totalTipoBosque.setScale(4, BigDecimal.ROUND_HALF_UP));

			InventarioEspecieDTO inventarioEspecieDetalle = new InventarioEspecieDTO();
			List<InventarioEspecieDTO> inventarioEspecieDetalles = new ArrayList<>();

			List<InventarioForestalAnexo3DetalleDTO> listInventarioForestalAnexo3DetalleDTO = inventarioCensoForestalDetalleRepository
					.ListarInventarioForestalAnexo3Detalle(invd.getIdPlanManejo(), invd.getIdBloque(),
							invd.getIdTipoBosque(), invd.getAreaTipoBosque());

			for (InventarioForestalAnexo3DetalleDTO idet : listInventarioForestalAnexo3DetalleDTO) {
				inventarioEspecieDetalles = new ArrayList<>();
				inventarioEspecieDetalle = new InventarioEspecieDTO();
				inventarioEspecieDetalle.setValor("N");
				inventarioEspecieDetalle.setValor20a30(idet.getN20a30());
				inventarioEspecieDetalle.setValor30a40(idet.getN30a40());
				inventarioEspecieDetalle.setValor40a50(idet.getN40a50());
				inventarioEspecieDetalle.setValor50a60(idet.getN50a60());
				inventarioEspecieDetalle.setValor60a70(idet.getN60a70());
				inventarioEspecieDetalle.setValor70amas(idet.getN70amas());
				/*
				 * inventarioEspecieDetalle.setValorSuma((inventarioEspecieDetalle.getValor20a30
				 * ()
				 * .add(inventarioEspecieDetalle.getValor30a40()
				 * .add(inventarioEspecieDetalle.getValor40a50()
				 * .add(inventarioEspecieDetalle.getValor50a60()
				 * .add(inventarioEspecieDetalle.getValor60a70()
				 * .add(inventarioEspecieDetalle.getValor70amas()))))))
				 * .setScale(2, RoundingMode.HALF_UP));
				 * inventarioEspecieDetalle.setValorTotalTipobosque(
				 * (inventarioEspecieDetalle.getValorSuma().multiply(invd.getAreaTipoBosque())).
				 * setScale(2,
				 * RoundingMode.HALF_UP));
				 */
				inventarioEspecieDetalle.setValorSuma(idet.getTotalNha());
				inventarioEspecieDetalle.setValorTotalTipobosque(idet.getTotalN());

				sumaTotalN20a30VP = sumaTotalN20a30VP.add(inventarioEspecieDetalle.getValor20a30());
				sumaTotalN30a40VP = sumaTotalN30a40VP.add(inventarioEspecieDetalle.getValor30a40());
				sumaTotalN40a50VP = sumaTotalN40a50VP.add(inventarioEspecieDetalle.getValor40a50());
				sumaTotalN50a60VP = sumaTotalN50a60VP.add(inventarioEspecieDetalle.getValor50a60());
				sumaTotalN60a70VP = sumaTotalN60a70VP.add(inventarioEspecieDetalle.getValor60a70());
				sumaTotalN70amasVP = sumaTotalN70amasVP.add(inventarioEspecieDetalle.getValor70amas());
				sumaTotalNHAVP = sumaTotalNHAVP.add(inventarioEspecieDetalle.getValorSuma());
				sumaTotalNTipoBosqueVP = sumaTotalNTipoBosqueVP.add(inventarioEspecieDetalle.getValorTotalTipobosque());

				inventarioEspecieDetalles.add(inventarioEspecieDetalle);
				// idet.setInventarioEspecies.(inventarioEspecieDetalle);

				inventarioEspecieDetalle = new InventarioEspecieDTO();
				inventarioEspecieDetalle.setValor("AB m2");
				inventarioEspecieDetalle.setValor20a30(idet.getAb20a30());
				inventarioEspecieDetalle.setValor30a40(idet.getAb30a40());
				inventarioEspecieDetalle.setValor40a50(idet.getAb40a50());
				inventarioEspecieDetalle.setValor50a60(idet.getAb50a60());
				inventarioEspecieDetalle.setValor60a70(idet.getAb60a70());
				inventarioEspecieDetalle.setValor70amas(idet.getAb70amas());
				/*
				 * inventarioEspecieDetalle.setValorSuma((inventarioEspecieDetalle.getValor20a30
				 * ()
				 * .add(inventarioEspecieDetalle.getValor30a40()
				 * .add(inventarioEspecieDetalle.getValor40a50()
				 * .add(inventarioEspecieDetalle.getValor50a60()
				 * .add(inventarioEspecieDetalle.getValor60a70()
				 * .add(inventarioEspecieDetalle.getValor70amas()))))))
				 * .setScale(3, RoundingMode.HALF_UP));
				 * inventarioEspecieDetalle.setValorTotalTipobosque(
				 * (inventarioEspecieDetalle.getValorSuma().multiply(invd.getAreaTipoBosque())).
				 * setScale(3,
				 * RoundingMode.HALF_UP));
				 */
				inventarioEspecieDetalle.setValorSuma(idet.getTotalAbha());
				inventarioEspecieDetalle.setValorTotalTipobosque(idet.getTotalAb());

				sumaTotalAB20a30VP = sumaTotalAB20a30VP.add(inventarioEspecieDetalle.getValor20a30());
				sumaTotalAB30a40VP = sumaTotalAB30a40VP.add(inventarioEspecieDetalle.getValor30a40());
				sumaTotalAB40a50VP = sumaTotalAB40a50VP.add(inventarioEspecieDetalle.getValor40a50());
				sumaTotalAB50a60VP = sumaTotalAB50a60VP.add(inventarioEspecieDetalle.getValor50a60());
				sumaTotalAB60a70VP = sumaTotalAB60a70VP.add(inventarioEspecieDetalle.getValor60a70());
				sumaTotalAB70amasVP = sumaTotalAB70amasVP.add(inventarioEspecieDetalle.getValor70amas());
				sumaTotalABHAVP = sumaTotalABHAVP.add(inventarioEspecieDetalle.getValorSuma());
				sumaTotalABTipoBosqueVP = sumaTotalABTipoBosqueVP
						.add(inventarioEspecieDetalle.getValorTotalTipobosque());

				inventarioEspecieDetalles.add(inventarioEspecieDetalle);

				inventarioEspecieDetalle = new InventarioEspecieDTO();
				inventarioEspecieDetalle.setValor("Vp m3");
				inventarioEspecieDetalle.setValor20a30(idet.getV20a30());
				inventarioEspecieDetalle.setValor30a40(idet.getV30a40());
				inventarioEspecieDetalle.setValor40a50(idet.getV40a50());
				inventarioEspecieDetalle.setValor50a60(idet.getV50a60());
				inventarioEspecieDetalle.setValor60a70(idet.getV60a70());
				inventarioEspecieDetalle.setValor70amas(idet.getV70amas());
				/*
				 * inventarioEspecieDetalle.setValorSuma((inventarioEspecieDetalle.getValor20a30
				 * ()
				 * .add(inventarioEspecieDetalle.getValor30a40()
				 * .add(inventarioEspecieDetalle.getValor40a50()
				 * .add(inventarioEspecieDetalle.getValor50a60()
				 * .add(inventarioEspecieDetalle.getValor60a70()
				 * .add(inventarioEspecieDetalle.getValor70amas()))))))
				 * .setScale(3, RoundingMode.HALF_UP));
				 * inventarioEspecieDetalle.setValorTotalTipobosque(
				 * (inventarioEspecieDetalle.getValorSuma().multiply(invd.getAreaTipoBosque())).
				 * setScale(3,
				 * RoundingMode.HALF_UP));
				 */
				inventarioEspecieDetalle.setValorSuma(idet.getTotalVha());
				inventarioEspecieDetalle.setValorTotalTipobosque(idet.getTotalV());

				sumaTotalV20a30VP = sumaTotalV20a30VP.add(inventarioEspecieDetalle.getValor20a30());
				sumaTotalV30a40VP = sumaTotalV30a40VP.add(inventarioEspecieDetalle.getValor30a40());
				sumaTotalV40a50VP = sumaTotalV40a50VP.add(inventarioEspecieDetalle.getValor40a50());
				sumaTotalV50a60VP = sumaTotalV50a60VP.add(inventarioEspecieDetalle.getValor50a60());
				sumaTotalV60a70VP = sumaTotalV60a70VP.add(inventarioEspecieDetalle.getValor60a70());
				sumaTotalV70amasVP = sumaTotalV70amasVP.add(inventarioEspecieDetalle.getValor70amas());
				sumaTotalVHAVP = sumaTotalVHAVP.add(inventarioEspecieDetalle.getValorSuma());
				sumaTotalVTipoBosqueVP = sumaTotalVTipoBosqueVP.add(inventarioEspecieDetalle.getValorTotalTipobosque());

				inventarioEspecieDetalles.add(inventarioEspecieDetalle);
				idet.setInventarioEspecies(inventarioEspecieDetalles);
				// lstInventarioForestalAnexo3Potencial[a] = this.inventarioForestalAnexo3;
			}

			invd.setListInventarioForestalAnexo3DetalleDTO(listInventarioForestalAnexo3DetalleDTO);
			// System.out.println("listInventarioForestalAnexo3DetalleDTO:
			// "+listInventarioForestalAnexo3DetalleDTO.size());
		}

		sumaTotalN20a30VP = sumaTotalN20a30VP.setScale(2, RoundingMode.HALF_UP);
		sumaTotalN30a40VP = sumaTotalN30a40VP.setScale(2, RoundingMode.HALF_UP);
		sumaTotalN40a50VP = sumaTotalN40a50VP.setScale(2, RoundingMode.HALF_UP);
		sumaTotalN50a60VP = sumaTotalN50a60VP.setScale(2, RoundingMode.HALF_UP);
		sumaTotalN60a70VP = sumaTotalN60a70VP.setScale(2, RoundingMode.HALF_UP);
		sumaTotalN70amasVP = sumaTotalN70amasVP.setScale(2, RoundingMode.HALF_UP);
		sumaTotalAB20a30VP = sumaTotalAB20a30VP.setScale(3, RoundingMode.HALF_UP);
		sumaTotalAB30a40VP = sumaTotalAB30a40VP.setScale(3, RoundingMode.HALF_UP);
		sumaTotalAB40a50VP = sumaTotalAB40a50VP.setScale(3, RoundingMode.HALF_UP);
		sumaTotalAB50a60VP = sumaTotalAB50a60VP.setScale(3, RoundingMode.HALF_UP);
		sumaTotalAB60a70VP = sumaTotalAB60a70VP.setScale(3, RoundingMode.HALF_UP);
		sumaTotalAB70amasVP = sumaTotalAB70amasVP.setScale(3, RoundingMode.HALF_UP);
		sumaTotalV20a30VP = sumaTotalV20a30VP.setScale(3, RoundingMode.HALF_UP);
		sumaTotalV30a40VP = sumaTotalV30a40VP.setScale(3, RoundingMode.HALF_UP);
		sumaTotalV40a50VP = sumaTotalV40a50VP.setScale(3, RoundingMode.HALF_UP);
		sumaTotalV50a60VP = sumaTotalV50a60VP.setScale(3, RoundingMode.HALF_UP);
		sumaTotalV60a70VP = sumaTotalV60a70VP.setScale(3, RoundingMode.HALF_UP);
		sumaTotalV70amasVP = sumaTotalV70amasVP.setScale(3, RoundingMode.HALF_UP);

		sumaTotalNHAVP = sumaTotalNHAVP.setScale(2, RoundingMode.HALF_UP);
		sumaTotalABHAVP = sumaTotalABHAVP.setScale(3, RoundingMode.HALF_UP);
		sumaTotalVHAVP = sumaTotalVHAVP.setScale(3, RoundingMode.HALF_UP);
		sumaTotalNTipoBosqueVP = sumaTotalNTipoBosqueVP.setScale(2, RoundingMode.HALF_UP);
		sumaTotalABTipoBosqueVP = sumaTotalABTipoBosqueVP.setScale(3, RoundingMode.HALF_UP);
		sumaTotalVTipoBosqueVP = sumaTotalVTipoBosqueVP.setScale(3, RoundingMode.HALF_UP);

		// inventarioForestalAnexo3 = new InventarioForestalAnexo3Model();
		ResultadoInventarioAnexo3DTO resultadoInventarioAnexo3 = new ResultadoInventarioAnexo3DTO();

		resultadoInventarioAnexo3.setSumaTotalAreaVP(sumaTotalAreaVP);
		resultadoInventarioAnexo3.setSumaTotalTipoBosqueVP(sumaTotalTipoBosqueVP);

		resultadoInventarioAnexo3.setSumaTotalN20a30VP(sumaTotalN20a30VP);
		resultadoInventarioAnexo3.setSumaTotalN30a40VP(sumaTotalN30a40VP);
		resultadoInventarioAnexo3.setSumaTotalN40a50VP(sumaTotalN40a50VP);
		resultadoInventarioAnexo3.setSumaTotalN50a60VP(sumaTotalN50a60VP);
		resultadoInventarioAnexo3.setSumaTotalN60a70VP(sumaTotalN60a70VP);
		resultadoInventarioAnexo3.setSumaTotalN70amasVP(sumaTotalN70amasVP);
		resultadoInventarioAnexo3.setSumaTotalAB20a30VP(sumaTotalAB20a30VP);
		resultadoInventarioAnexo3.setSumaTotalAB30a40VP(sumaTotalAB30a40VP);
		resultadoInventarioAnexo3.setSumaTotalAB40a50VP(sumaTotalAB40a50VP);
		resultadoInventarioAnexo3.setSumaTotalAB50a60VP(sumaTotalAB50a60VP);
		resultadoInventarioAnexo3.setSumaTotalAB60a70VP(sumaTotalAB60a70VP);
		resultadoInventarioAnexo3.setSumaTotalAB70amasVP(sumaTotalAB70amasVP);
		resultadoInventarioAnexo3.setSumaTotalV20a30VP(sumaTotalV20a30VP);
		resultadoInventarioAnexo3.setSumaTotalV30a40VP(sumaTotalV30a40VP);
		resultadoInventarioAnexo3.setSumaTotalV40a50VP(sumaTotalV40a50VP);
		resultadoInventarioAnexo3.setSumaTotalV50a60VP(sumaTotalV50a60VP);
		resultadoInventarioAnexo3.setSumaTotalV60a70VP(sumaTotalV60a70VP);
		resultadoInventarioAnexo3.setSumaTotalV70amasVP(sumaTotalV70amasVP);

		resultadoInventarioAnexo3.setSumaTotalNHAVP(sumaTotalNHAVP);
		resultadoInventarioAnexo3.setSumaTotalABHAVP(sumaTotalABHAVP);
		resultadoInventarioAnexo3.setSumaTotalVHAVP(sumaTotalVHAVP);
		resultadoInventarioAnexo3.setSumaTotalNTipoBosqueVP(sumaTotalNTipoBosqueVP);
		resultadoInventarioAnexo3.setSumaTotalABTipoBosqueVP(sumaTotalABTipoBosqueVP);
		resultadoInventarioAnexo3.setSumaTotalVTipoBosqueVP(sumaTotalVTipoBosqueVP);

		resultadoInventarioAnexo3.setInventarioForestalAnexo3(lstInventarioForestalAnexo3);
		result.setItem(resultadoInventarioAnexo3);
		result.setIsSuccess(true);
		result.setMessage("Se lista la información correctamente.");
		return result;

	}

	// PERMISOS
	@Override
	public ResultEntity ListarInventarioForestalPotencialPermisos(Integer idPlanManejo) throws Exception {
		ResultEntity result = new ResultEntity();

		BigDecimal sumaTotalAreaVP = BigDecimal.valueOf(0);
		BigDecimal sumaTotalTipoBosqueVP = BigDecimal.valueOf(0);
		// this.bloquesVP = ''
		BigDecimal sumaTotalArea = BigDecimal.valueOf(0);
		BigDecimal sumaTotalTipoBosque = BigDecimal.valueOf(0);
		// let bloques:any = [];

		// BigDecimal sumaTotalN20a30VP= BigDecimal.valueOf(0);
		BigDecimal sumaTotalN30a40VP = BigDecimal.valueOf(0);
		BigDecimal sumaTotalN40a50VP = BigDecimal.valueOf(0);
		BigDecimal sumaTotalN50a60VP = BigDecimal.valueOf(0);
		BigDecimal sumaTotalN60a70VP = BigDecimal.valueOf(0);
		BigDecimal sumaTotalN70a80VP = BigDecimal.valueOf(0);
		BigDecimal sumaTotalN80a90VP = BigDecimal.valueOf(0);
		BigDecimal sumaTotalN90amasVP = BigDecimal.valueOf(0);
		// BigDecimal sumaTotalAB20a30VP= BigDecimal.valueOf(0);
		BigDecimal sumaTotalAB30a40VP = BigDecimal.valueOf(0);
		BigDecimal sumaTotalAB40a50VP = BigDecimal.valueOf(0);
		BigDecimal sumaTotalAB50a60VP = BigDecimal.valueOf(0);
		BigDecimal sumaTotalAB60a70VP = BigDecimal.valueOf(0);
		BigDecimal sumaTotalAB70a80VP = BigDecimal.valueOf(0);
		BigDecimal sumaTotalAB80a90VP = BigDecimal.valueOf(0);
		BigDecimal sumaTotalAB90amasVP = BigDecimal.valueOf(0);
		// BigDecimal sumaTotalV20a30VP= BigDecimal.valueOf(0);
		BigDecimal sumaTotalV30a40VP = BigDecimal.valueOf(0);
		BigDecimal sumaTotalV40a50VP = BigDecimal.valueOf(0);
		BigDecimal sumaTotalV50a60VP = BigDecimal.valueOf(0);
		BigDecimal sumaTotalV60a70VP = BigDecimal.valueOf(0);
		BigDecimal sumaTotalV70a80VP = BigDecimal.valueOf(0);
		BigDecimal sumaTotalV80a90VP = BigDecimal.valueOf(0);
		BigDecimal sumaTotalV90amasVP = BigDecimal.valueOf(0);

		BigDecimal sumaTotalNHAVP = BigDecimal.valueOf(0);
		BigDecimal sumaTotalABHAVP = BigDecimal.valueOf(0);
		BigDecimal sumaTotalVHAVP = BigDecimal.valueOf(0);
		BigDecimal sumaTotalNTipoBosqueVP = BigDecimal.valueOf(0);
		BigDecimal sumaTotalABTipoBosqueVP = BigDecimal.valueOf(0);
		BigDecimal sumaTotalVTipoBosqueVP = BigDecimal.valueOf(0);

		List<InventarioForestalAnexo3DTO> lstInventarioForestalAnexo3 = inventarioCensoForestalDetalleRepository
				.ListarInventarioForestalAnexo3(idPlanManejo);
		// System.out.println("lstInventarioForestalAnexo3:
		// "+lstInventarioForestalAnexo3.size());
		// InventarioForestalAnexo3DTO inventarioForestalAnexo3 = new
		// InventarioForestalAnexo3DTO();
		for (InventarioForestalAnexo3DTO invd : lstInventarioForestalAnexo3) {

			InventarioEspecieDTO inventarioEspecieDetalle = new InventarioEspecieDTO();
			List<InventarioEspecieDTO> inventarioEspecieDetalles = new ArrayList<>();

			List<InventarioForestalAnexo3DetalleDTO> listInventarioForestalAnexo3DetalleDTO = inventarioCensoForestalDetalleRepository
					.ListarInventarioForestalPotencialPermisosDetalle(invd.getIdPlanManejo(), 0,
							invd.getIdTipoBosque());

			for (InventarioForestalAnexo3DetalleDTO idet : listInventarioForestalAnexo3DetalleDTO) {
				inventarioEspecieDetalles = new ArrayList<>();
				inventarioEspecieDetalle = new InventarioEspecieDTO();
				inventarioEspecieDetalle.setValor("N");
				// inventarioEspecieDetalle.setValor20a30(idet.getN20a30());
				inventarioEspecieDetalle.setValor30a40(idet.getN30a40());
				inventarioEspecieDetalle.setValor40a50(idet.getN40a50());
				inventarioEspecieDetalle.setValor50a60(idet.getN50a60());
				inventarioEspecieDetalle.setValor60a70(idet.getN60a70());
				inventarioEspecieDetalle.setValor70a80(idet.getN70a80());
				inventarioEspecieDetalle.setValor80a90(idet.getN80a90());
				inventarioEspecieDetalle.setValor90amas(idet.getN90amas());
				inventarioEspecieDetalle.setValorSuma((inventarioEspecieDetalle.getValor30a40()
						.add(inventarioEspecieDetalle.getValor40a50()
								.add(inventarioEspecieDetalle.getValor50a60()
										.add(inventarioEspecieDetalle.getValor60a70()
												.add(inventarioEspecieDetalle.getValor70a80()
														.add(inventarioEspecieDetalle.getValor80a90()
																.add(inventarioEspecieDetalle.getValor90amas())))))))
						.setScale(2, RoundingMode.HALF_UP));
				inventarioEspecieDetalle.setValorTotalTipobosque(
						(inventarioEspecieDetalle.getValorSuma().multiply(invd.getAreaTipoBosque())).setScale(2,
								RoundingMode.HALF_UP));
				// sumaTotalN20a30VP =
				// sumaTotalN20a30VP.add(inventarioEspecieDetalle.getValor20a30());
				sumaTotalN30a40VP = sumaTotalN30a40VP.add(inventarioEspecieDetalle.getValor30a40());
				sumaTotalN40a50VP = sumaTotalN40a50VP.add(inventarioEspecieDetalle.getValor40a50());
				sumaTotalN50a60VP = sumaTotalN50a60VP.add(inventarioEspecieDetalle.getValor50a60());
				sumaTotalN60a70VP = sumaTotalN60a70VP.add(inventarioEspecieDetalle.getValor60a70());
				sumaTotalN70a80VP = sumaTotalN70a80VP.add(inventarioEspecieDetalle.getValor70a80());
				sumaTotalN80a90VP = sumaTotalN80a90VP.add(inventarioEspecieDetalle.getValor80a90());
				sumaTotalN90amasVP = sumaTotalN90amasVP.add(inventarioEspecieDetalle.getValor90amas());
				sumaTotalNHAVP = sumaTotalNHAVP.add(inventarioEspecieDetalle.getValorSuma());
				sumaTotalNTipoBosqueVP = sumaTotalNTipoBosqueVP.add(inventarioEspecieDetalle.getValorTotalTipobosque());

				inventarioEspecieDetalles.add(inventarioEspecieDetalle);
				// idet.setInventarioEspecies.(inventarioEspecieDetalle);

				inventarioEspecieDetalle = new InventarioEspecieDTO();
				inventarioEspecieDetalle.setValor("AB m2");
				// inventarioEspecieDetalle.setValor20a30(idet.getAb20a30());
				inventarioEspecieDetalle.setValor30a40(idet.getAb30a40());
				inventarioEspecieDetalle.setValor40a50(idet.getAb40a50());
				inventarioEspecieDetalle.setValor50a60(idet.getAb50a60());
				inventarioEspecieDetalle.setValor60a70(idet.getAb60a70());
				inventarioEspecieDetalle.setValor70a80(idet.getAb70a80());
				inventarioEspecieDetalle.setValor80a90(idet.getAb80a90());
				inventarioEspecieDetalle.setValor90amas(idet.getAb90amas());
				inventarioEspecieDetalle.setValorSuma((inventarioEspecieDetalle.getValor30a40()
						.add(inventarioEspecieDetalle.getValor40a50()
								.add(inventarioEspecieDetalle.getValor50a60()
										.add(inventarioEspecieDetalle.getValor60a70()
												.add(inventarioEspecieDetalle.getValor70a80()
														.add(inventarioEspecieDetalle.getValor80a90()
																.add(inventarioEspecieDetalle.getValor90amas())))))))
						.setScale(3, RoundingMode.HALF_UP));
				inventarioEspecieDetalle.setValorTotalTipobosque(
						(inventarioEspecieDetalle.getValorSuma().multiply(invd.getAreaTipoBosque())).setScale(3,
								RoundingMode.HALF_UP));
				// sumaTotalAB20a30VP =
				// sumaTotalAB20a30VP.add(inventarioEspecieDetalle.getValor20a30());
				sumaTotalAB30a40VP = sumaTotalAB30a40VP.add(inventarioEspecieDetalle.getValor30a40());
				sumaTotalAB40a50VP = sumaTotalAB40a50VP.add(inventarioEspecieDetalle.getValor40a50());
				sumaTotalAB50a60VP = sumaTotalAB50a60VP.add(inventarioEspecieDetalle.getValor50a60());
				sumaTotalAB60a70VP = sumaTotalAB60a70VP.add(inventarioEspecieDetalle.getValor60a70());
				sumaTotalAB70a80VP = sumaTotalAB70a80VP.add(inventarioEspecieDetalle.getValor70a80());
				sumaTotalAB80a90VP = sumaTotalAB80a90VP.add(inventarioEspecieDetalle.getValor80a90());
				sumaTotalAB90amasVP = sumaTotalAB90amasVP.add(inventarioEspecieDetalle.getValor90amas());
				sumaTotalABHAVP = sumaTotalABHAVP.add(inventarioEspecieDetalle.getValorSuma());
				sumaTotalABTipoBosqueVP = sumaTotalABTipoBosqueVP
						.add(inventarioEspecieDetalle.getValorTotalTipobosque());

				inventarioEspecieDetalles.add(inventarioEspecieDetalle);

				inventarioEspecieDetalle = new InventarioEspecieDTO();
				inventarioEspecieDetalle.setValor("Vp m3");
				// inventarioEspecieDetalle.setValor20a30(idet.getV20a30());
				inventarioEspecieDetalle.setValor30a40(idet.getV30a40());
				inventarioEspecieDetalle.setValor40a50(idet.getV40a50());
				inventarioEspecieDetalle.setValor50a60(idet.getV50a60());
				inventarioEspecieDetalle.setValor60a70(idet.getV60a70());
				inventarioEspecieDetalle.setValor70a80(idet.getV70a80());
				inventarioEspecieDetalle.setValor80a90(idet.getV80a90());
				inventarioEspecieDetalle.setValor90amas(idet.getV90amas());
				inventarioEspecieDetalle.setValorSuma((inventarioEspecieDetalle.getValor30a40()
						.add(inventarioEspecieDetalle.getValor40a50()
								.add(inventarioEspecieDetalle.getValor50a60()
										.add(inventarioEspecieDetalle.getValor60a70()
												.add(inventarioEspecieDetalle.getValor70a80()
														.add(inventarioEspecieDetalle.getValor80a90()
																.add(inventarioEspecieDetalle.getValor90amas())))))))
						.setScale(3, RoundingMode.HALF_UP));
				inventarioEspecieDetalle.setValorTotalTipobosque(
						(inventarioEspecieDetalle.getValorSuma().multiply(invd.getAreaTipoBosque())).setScale(3,
								RoundingMode.HALF_UP));
				// sumaTotalV20a30VP =
				// sumaTotalV20a30VP.add(inventarioEspecieDetalle.getValor20a30());
				sumaTotalV30a40VP = sumaTotalV30a40VP.add(inventarioEspecieDetalle.getValor30a40());
				sumaTotalV40a50VP = sumaTotalV40a50VP.add(inventarioEspecieDetalle.getValor40a50());
				sumaTotalV50a60VP = sumaTotalV50a60VP.add(inventarioEspecieDetalle.getValor50a60());
				sumaTotalV60a70VP = sumaTotalV60a70VP.add(inventarioEspecieDetalle.getValor60a70());
				sumaTotalV60a70VP = sumaTotalV70a80VP.add(inventarioEspecieDetalle.getValor70a80());
				sumaTotalV60a70VP = sumaTotalV80a90VP.add(inventarioEspecieDetalle.getValor80a90());
				sumaTotalV90amasVP = sumaTotalV90amasVP.add(inventarioEspecieDetalle.getValor90amas());
				sumaTotalVHAVP = sumaTotalVHAVP.add(inventarioEspecieDetalle.getValorSuma());
				sumaTotalVTipoBosqueVP = sumaTotalVTipoBosqueVP.add(inventarioEspecieDetalle.getValorTotalTipobosque());

				inventarioEspecieDetalles.add(inventarioEspecieDetalle);
				idet.setInventarioEspecies(inventarioEspecieDetalles);
				// lstInventarioForestalAnexo3Potencial[a] = this.inventarioForestalAnexo3;
			}

			invd.setListInventarioForestalAnexo3DetalleDTO(listInventarioForestalAnexo3DetalleDTO);
			// System.out.println("listInventarioForestalAnexo3DetalleDTO:
			// "+listInventarioForestalAnexo3DetalleDTO.size());
		}

		// sumaTotalN20a30VP=sumaTotalN20a30VP.setScale(2, RoundingMode.HALF_UP);
		sumaTotalN30a40VP = sumaTotalN30a40VP.setScale(2, RoundingMode.HALF_UP);
		sumaTotalN40a50VP = sumaTotalN40a50VP.setScale(2, RoundingMode.HALF_UP);
		sumaTotalN50a60VP = sumaTotalN50a60VP.setScale(2, RoundingMode.HALF_UP);
		sumaTotalN60a70VP = sumaTotalN60a70VP.setScale(2, RoundingMode.HALF_UP);
		sumaTotalN70a80VP = sumaTotalN70a80VP.setScale(2, RoundingMode.HALF_UP);
		sumaTotalN80a90VP = sumaTotalN80a90VP.setScale(2, RoundingMode.HALF_UP);
		sumaTotalN90amasVP = sumaTotalN90amasVP.setScale(2, RoundingMode.HALF_UP);
		// sumaTotalAB20a30VP=sumaTotalAB20a30VP.setScale(3, RoundingMode.HALF_UP);
		sumaTotalAB30a40VP = sumaTotalAB30a40VP.setScale(3, RoundingMode.HALF_UP);
		sumaTotalAB40a50VP = sumaTotalAB40a50VP.setScale(3, RoundingMode.HALF_UP);
		sumaTotalAB50a60VP = sumaTotalAB50a60VP.setScale(3, RoundingMode.HALF_UP);
		sumaTotalAB60a70VP = sumaTotalAB60a70VP.setScale(3, RoundingMode.HALF_UP);
		sumaTotalAB70a80VP = sumaTotalAB70a80VP.setScale(3, RoundingMode.HALF_UP);
		sumaTotalAB80a90VP = sumaTotalAB80a90VP.setScale(3, RoundingMode.HALF_UP);
		sumaTotalAB90amasVP = sumaTotalAB90amasVP.setScale(3, RoundingMode.HALF_UP);
		// sumaTotalV20a30VP=sumaTotalV20a30VP.setScale(3, RoundingMode.HALF_UP);
		sumaTotalV30a40VP = sumaTotalV30a40VP.setScale(3, RoundingMode.HALF_UP);
		sumaTotalV40a50VP = sumaTotalV40a50VP.setScale(3, RoundingMode.HALF_UP);
		sumaTotalV50a60VP = sumaTotalV50a60VP.setScale(3, RoundingMode.HALF_UP);
		sumaTotalV60a70VP = sumaTotalV60a70VP.setScale(3, RoundingMode.HALF_UP);
		sumaTotalV70a80VP = sumaTotalV70a80VP.setScale(3, RoundingMode.HALF_UP);
		sumaTotalV80a90VP = sumaTotalV80a90VP.setScale(3, RoundingMode.HALF_UP);
		sumaTotalV90amasVP = sumaTotalV90amasVP.setScale(3, RoundingMode.HALF_UP);

		sumaTotalNHAVP = sumaTotalNHAVP.setScale(2, RoundingMode.HALF_UP);
		sumaTotalABHAVP = sumaTotalABHAVP.setScale(3, RoundingMode.HALF_UP);
		sumaTotalVHAVP = sumaTotalVHAVP.setScale(3, RoundingMode.HALF_UP);
		sumaTotalNTipoBosqueVP = sumaTotalNTipoBosqueVP.setScale(2, RoundingMode.HALF_UP);
		sumaTotalABTipoBosqueVP = sumaTotalABTipoBosqueVP.setScale(3, RoundingMode.HALF_UP);
		sumaTotalVTipoBosqueVP = sumaTotalVTipoBosqueVP.setScale(3, RoundingMode.HALF_UP);

		// inventarioForestalAnexo3 = new InventarioForestalAnexo3Model();
		ResultadoInventarioAnexo3DTO resultadoInventarioAnexo3 = new ResultadoInventarioAnexo3DTO();

		resultadoInventarioAnexo3.setSumaTotalAreaVP(sumaTotalAreaVP);
		resultadoInventarioAnexo3.setSumaTotalTipoBosqueVP(sumaTotalTipoBosqueVP);

		// resultadoInventarioAnexo3.setSumaTotalN20a30VP(sumaTotalN20a30VP);
		resultadoInventarioAnexo3.setSumaTotalN30a40VP(sumaTotalN30a40VP);
		resultadoInventarioAnexo3.setSumaTotalN40a50VP(sumaTotalN40a50VP);
		resultadoInventarioAnexo3.setSumaTotalN50a60VP(sumaTotalN50a60VP);
		resultadoInventarioAnexo3.setSumaTotalN60a70VP(sumaTotalN60a70VP);
		resultadoInventarioAnexo3.setSumaTotalN70a80VP(sumaTotalN70a80VP);
		resultadoInventarioAnexo3.setSumaTotalN80a90VP(sumaTotalN80a90VP);
		resultadoInventarioAnexo3.setSumaTotalN90amasVP(sumaTotalN90amasVP);
		// resultadoInventarioAnexo3.setSumaTotalAB20a30VP(sumaTotalAB20a30VP);
		resultadoInventarioAnexo3.setSumaTotalAB30a40VP(sumaTotalAB30a40VP);
		resultadoInventarioAnexo3.setSumaTotalAB40a50VP(sumaTotalAB40a50VP);
		resultadoInventarioAnexo3.setSumaTotalAB50a60VP(sumaTotalAB50a60VP);
		resultadoInventarioAnexo3.setSumaTotalAB60a70VP(sumaTotalAB60a70VP);
		resultadoInventarioAnexo3.setSumaTotalAB70a80VP(sumaTotalAB70a80VP);
		resultadoInventarioAnexo3.setSumaTotalAB80a90VP(sumaTotalAB80a90VP);
		resultadoInventarioAnexo3.setSumaTotalAB90amasVP(sumaTotalAB90amasVP);
		// resultadoInventarioAnexo3.setSumaTotalV20a30VP(sumaTotalV20a30VP);
		resultadoInventarioAnexo3.setSumaTotalV30a40VP(sumaTotalV30a40VP);
		resultadoInventarioAnexo3.setSumaTotalV40a50VP(sumaTotalV40a50VP);
		resultadoInventarioAnexo3.setSumaTotalV50a60VP(sumaTotalV50a60VP);
		resultadoInventarioAnexo3.setSumaTotalV60a70VP(sumaTotalV60a70VP);
		resultadoInventarioAnexo3.setSumaTotalV70a80VP(sumaTotalV70a80VP);
		resultadoInventarioAnexo3.setSumaTotalV80a90VP(sumaTotalV80a90VP);
		resultadoInventarioAnexo3.setSumaTotalV90amasVP(sumaTotalV90amasVP);

		resultadoInventarioAnexo3.setSumaTotalNHAVP(sumaTotalNHAVP);
		resultadoInventarioAnexo3.setSumaTotalABHAVP(sumaTotalABHAVP);
		resultadoInventarioAnexo3.setSumaTotalVHAVP(sumaTotalVHAVP);
		resultadoInventarioAnexo3.setSumaTotalNTipoBosqueVP(sumaTotalNTipoBosqueVP);
		resultadoInventarioAnexo3.setSumaTotalABTipoBosqueVP(sumaTotalABTipoBosqueVP);
		resultadoInventarioAnexo3.setSumaTotalVTipoBosqueVP(sumaTotalVTipoBosqueVP);

		resultadoInventarioAnexo3.setInventarioForestalAnexo3(lstInventarioForestalAnexo3);
		result.setItem(resultadoInventarioAnexo3);
		result.setIsSuccess(true);
		result.setMessage("Se lista la información correctamente.");
		return result;

	}

	@Override
	public ResultEntity ListarInventarioForestalFustalConcesion(Integer idPlanManejo) throws Exception {
		ResultEntity result = new ResultEntity();

		BigDecimal sumaTotalAreaVP = BigDecimal.valueOf(0);
		BigDecimal sumaTotalTipoBosqueVP = BigDecimal.valueOf(0);
		// this.bloquesVP = ''
		BigDecimal sumaTotalArea = BigDecimal.valueOf(0);
		BigDecimal sumaTotalTipoBosque = BigDecimal.valueOf(0);
		// let bloques:any = [];

		BigDecimal sumaTotalN10a15VP = BigDecimal.valueOf(0);
		BigDecimal sumaTotalN15a20VP = BigDecimal.valueOf(0);

		BigDecimal sumaTotalAB10a15VP = BigDecimal.valueOf(0);
		BigDecimal sumaTotalAB15a20VP = BigDecimal.valueOf(0);

		// BigDecimal sumaTotalV10a15VP= BigDecimal.valueOf(0);
		// BigDecimal sumaTotalV15a20VP= BigDecimal.valueOf(0);

		BigDecimal sumaTotalNHAVP = BigDecimal.valueOf(0);
		BigDecimal sumaTotalABHAVP = BigDecimal.valueOf(0);
		// BigDecimal sumaTotalVHAVP = BigDecimal.valueOf(0);
		BigDecimal sumaTotalNTipoBosqueVP = BigDecimal.valueOf(0);
		BigDecimal sumaTotalABTipoBosqueVP = BigDecimal.valueOf(0);
		// BigDecimal sumaTotalVTipoBosqueVP = BigDecimal.valueOf(0);

		List<InventarioForestalAnexo3DTO> lstInventarioForestalAnexo3 = inventarioCensoForestalDetalleRepository
				.ListarInventarioForestalAnexo3(idPlanManejo);

		// APF INVOCAMOS A PLAN MANEJO GEOMETRIA PARA OBTENER EL AREA PRODUCCION
		// FORESTAL
		ResultClassEntity resultado = new ResultClassEntity();// listarTipoBosquePorBQyCatOrden
		PlanManejoGeometriaTipoBosqueDto dto = new PlanManejoGeometriaTipoBosqueDto();

		dto.setIdPlanManejo(idPlanManejo);
		if (lstInventarioForestalAnexo3.get(0).getTxBloque().equals("UMF")) {
			dto.setCodigoTipoGeometria("TPPARC");
		} else {
			dto.setCodigoTipoGeometria("TPQUIN");
		}

		resultado = planManejoGeometriaServiceImpl.listarTipoBosquePorBQyCatOrden(dto);
		List<PlanManejoGeometriaDivisionAdmResponse> listaDivisionAdminintrativa = new ArrayList<>();
		listaDivisionAdminintrativa = (List<PlanManejoGeometriaDivisionAdmResponse>) resultado.getData();
		System.out.println("listaDivisionAdminintrativa.size() ANEXO 3 " + listaDivisionAdminintrativa.size());

		// System.out.println("lstInventarioForestalAnexo3:
		// "+lstInventarioForestalAnexo3.size());
		// InventarioForestalAnexo3DTO inventarioForestalAnexo3 = new
		// InventarioForestalAnexo3DTO();
		for (InventarioForestalAnexo3DTO invd : lstInventarioForestalAnexo3) {
			BigDecimal totalTipoBosque = BigDecimal.ZERO;
			for (PlanManejoGeometriaDivisionAdmResponse da : listaDivisionAdminintrativa) {
				// OBTENER AFP SIN BLOQUES QUINQUENALES
				if (lstInventarioForestalAnexo3.get(0).getTxBloque().equals("UMF")) {
					// if(invd.getNombreBloque().equals(da.getNombre())){
					for (TipoBosqueEntity tb : da.getTipoBosque()) {
						if (tb.getDescripcion().equals(invd.getTxTipoBosque())) {
							totalTipoBosque = totalTipoBosque
									.add(BigDecimal.valueOf(tb.getArea()).divide(BigDecimal.valueOf(10000)));
						}
					}
					// }
					// OBTENER AFP CON BLOQUES QUINQUENALES
				} else {
					if (invd.getNombreBloque().equals(da.getNombre())) {
						for (TipoBosqueEntity tb : da.getTipoBosque()) {
							if (tb.getDescripcion().equals(invd.getTxTipoBosque())) {
								totalTipoBosque = totalTipoBosque
										.add(BigDecimal.valueOf(tb.getArea()).divide(BigDecimal.valueOf(10000)));
							}
						}
					}
				}

			}
			invd.setAreaTipoBosque(totalTipoBosque.setScale(4, BigDecimal.ROUND_HALF_UP));

			InventarioEspecieDTO inventarioEspecieDetalle = new InventarioEspecieDTO();
			List<InventarioEspecieDTO> inventarioEspecieDetalles = new ArrayList<>();

			List<InventarioForestalAnexo3DetalleDTO> listInventarioForestalAnexo3DetalleDTO = inventarioCensoForestalDetalleRepository
					.ListarInventarioForestalFustalConcesionDetalle(invd.getIdPlanManejo(), invd.getIdBloque(),
							invd.getIdTipoBosque(), invd.getAreaTipoBosque());

			for (InventarioForestalAnexo3DetalleDTO idet : listInventarioForestalAnexo3DetalleDTO) {
				inventarioEspecieDetalles = new ArrayList<>();
				inventarioEspecieDetalle = new InventarioEspecieDTO();
				inventarioEspecieDetalle.setValor("N");
				inventarioEspecieDetalle.setValor10a15(idet.getN10a15());
				inventarioEspecieDetalle.setValor15a20(idet.getN15a20());

				/*
				 * inventarioEspecieDetalle.setValorSuma(
				 * (inventarioEspecieDetalle.getValor10a15().add(inventarioEspecieDetalle.
				 * getValor15a20()))
				 * .setScale(2, RoundingMode.HALF_UP));
				 * inventarioEspecieDetalle.setValorTotalTipobosque(
				 * (inventarioEspecieDetalle.getValorSuma().multiply(invd.getAreaTipoBosque())).
				 * setScale(2,
				 * RoundingMode.HALF_UP));
				 */
				inventarioEspecieDetalle.setValorSuma(idet.getTotalNha());
				inventarioEspecieDetalle.setValorTotalTipobosque(idet.getTotalN());

				sumaTotalN10a15VP = sumaTotalN10a15VP.add(inventarioEspecieDetalle.getValor10a15());
				sumaTotalN15a20VP = sumaTotalN15a20VP.add(inventarioEspecieDetalle.getValor15a20());

				sumaTotalNHAVP = sumaTotalNHAVP.add(inventarioEspecieDetalle.getValorSuma());
				sumaTotalNTipoBosqueVP = sumaTotalNTipoBosqueVP.add(inventarioEspecieDetalle.getValorTotalTipobosque());

				inventarioEspecieDetalles.add(inventarioEspecieDetalle);

				inventarioEspecieDetalle = new InventarioEspecieDTO();
				inventarioEspecieDetalle.setValor("AB m2");
				inventarioEspecieDetalle.setValor10a15(idet.getAb10a15());
				inventarioEspecieDetalle.setValor15a20(idet.getAb15a20());

				/*
				 * inventarioEspecieDetalle.setValorSuma(
				 * (inventarioEspecieDetalle.getValor10a15().add(inventarioEspecieDetalle.
				 * getValor15a20()))
				 * .setScale(3, RoundingMode.HALF_UP));
				 * inventarioEspecieDetalle.setValorTotalTipobosque(
				 * (inventarioEspecieDetalle.getValorSuma().multiply(invd.getAreaTipoBosque())).
				 * setScale(3,
				 * RoundingMode.HALF_UP));
				 */
				inventarioEspecieDetalle.setValorSuma(idet.getTotalAbha());
				inventarioEspecieDetalle.setValorTotalTipobosque(idet.getTotalAb());

				sumaTotalAB10a15VP = sumaTotalAB10a15VP.add(inventarioEspecieDetalle.getValor10a15());
				sumaTotalAB15a20VP = sumaTotalAB15a20VP.add(inventarioEspecieDetalle.getValor15a20());

				sumaTotalABHAVP = sumaTotalABHAVP.add(inventarioEspecieDetalle.getValorSuma());
				sumaTotalABTipoBosqueVP = sumaTotalABTipoBosqueVP
						.add(inventarioEspecieDetalle.getValorTotalTipobosque());

				inventarioEspecieDetalles.add(inventarioEspecieDetalle);

				idet.setInventarioEspecies(inventarioEspecieDetalles);
				// lstInventarioForestalAnexo3Potencial[a] = this.inventarioForestalAnexo3;
			}

			invd.setListInventarioForestalAnexo3DetalleDTO(listInventarioForestalAnexo3DetalleDTO);
			// System.out.println("listInventarioForestalAnexo3DetalleDTO:
			// "+listInventarioForestalAnexo3DetalleDTO.size());
		}

		sumaTotalN10a15VP = sumaTotalN10a15VP.setScale(2, RoundingMode.HALF_UP);
		sumaTotalN15a20VP = sumaTotalN15a20VP.setScale(2, RoundingMode.HALF_UP);

		sumaTotalAB10a15VP = sumaTotalAB10a15VP.setScale(3, RoundingMode.HALF_UP);
		sumaTotalAB15a20VP = sumaTotalAB15a20VP.setScale(3, RoundingMode.HALF_UP);

		sumaTotalNHAVP = sumaTotalNHAVP.setScale(2, RoundingMode.HALF_UP);
		sumaTotalABHAVP = sumaTotalABHAVP.setScale(3, RoundingMode.HALF_UP);
		sumaTotalNTipoBosqueVP = sumaTotalNTipoBosqueVP.setScale(2, RoundingMode.HALF_UP);
		sumaTotalABTipoBosqueVP = sumaTotalABTipoBosqueVP.setScale(3, RoundingMode.HALF_UP);

		ResultadoInventarioAnexo3DTO resultadoInventarioAnexo3 = new ResultadoInventarioAnexo3DTO();

		resultadoInventarioAnexo3.setSumaTotalAreaVP(sumaTotalAreaVP);
		resultadoInventarioAnexo3.setSumaTotalTipoBosqueVP(sumaTotalTipoBosqueVP);

		resultadoInventarioAnexo3.setSumaTotalN10a15VP(sumaTotalN10a15VP);
		resultadoInventarioAnexo3.setSumaTotalN15a20VP(sumaTotalN15a20VP);

		resultadoInventarioAnexo3.setSumaTotalAB10a15VP(sumaTotalAB10a15VP);
		resultadoInventarioAnexo3.setSumaTotalAB15a20VP(sumaTotalAB15a20VP);

		resultadoInventarioAnexo3.setSumaTotalNHAVP(sumaTotalNHAVP);
		resultadoInventarioAnexo3.setSumaTotalABHAVP(sumaTotalABHAVP);
		resultadoInventarioAnexo3.setSumaTotalNTipoBosqueVP(sumaTotalNTipoBosqueVP);
		resultadoInventarioAnexo3.setSumaTotalABTipoBosqueVP(sumaTotalABTipoBosqueVP);

		resultadoInventarioAnexo3.setInventarioForestalAnexo3(lstInventarioForestalAnexo3);
		result.setItem(resultadoInventarioAnexo3);
		result.setIsSuccess(true);
		result.setMessage("Se lista la información correctamente.");
		return result;

	}

	@Override
	public ResultEntity ListarInventarioForestalFustalPermisos(Integer idPlanManejo) throws Exception {
		ResultEntity result = new ResultEntity();

		BigDecimal sumaTotalAreaVP = BigDecimal.valueOf(0);
		BigDecimal sumaTotalTipoBosqueVP = BigDecimal.valueOf(0);
		// this.bloquesVP = ''
		BigDecimal sumaTotalArea = BigDecimal.valueOf(0);
		BigDecimal sumaTotalTipoBosque = BigDecimal.valueOf(0);
		// let bloques:any = [];

		BigDecimal sumaTotalN10a20VP = BigDecimal.valueOf(0);
		BigDecimal sumaTotalN20a30VP = BigDecimal.valueOf(0);

		BigDecimal sumaTotalAB10a20VP = BigDecimal.valueOf(0);
		BigDecimal sumaTotalAB20a30VP = BigDecimal.valueOf(0);

		BigDecimal sumaTotalV10a20VP = BigDecimal.valueOf(0);
		BigDecimal sumaTotalV20a30VP = BigDecimal.valueOf(0);

		BigDecimal sumaTotalNHAVP = BigDecimal.valueOf(0);
		BigDecimal sumaTotalABHAVP = BigDecimal.valueOf(0);
		BigDecimal sumaTotalVHAVP = BigDecimal.valueOf(0);
		BigDecimal sumaTotalNTipoBosqueVP = BigDecimal.valueOf(0);
		BigDecimal sumaTotalABTipoBosqueVP = BigDecimal.valueOf(0);
		BigDecimal sumaTotalVTipoBosqueVP = BigDecimal.valueOf(0);

		List<InventarioForestalAnexo3DTO> lstInventarioForestalAnexo3 = inventarioCensoForestalDetalleRepository
				.ListarInventarioForestalAnexo3(idPlanManejo);
		// System.out.println("lstInventarioForestalAnexo3:
		// "+lstInventarioForestalAnexo3.size());
		// InventarioForestalAnexo3DTO inventarioForestalAnexo3 = new
		// InventarioForestalAnexo3DTO();
		for (InventarioForestalAnexo3DTO invd : lstInventarioForestalAnexo3) {

			InventarioEspecieDTO inventarioEspecieDetalle = new InventarioEspecieDTO();
			List<InventarioEspecieDTO> inventarioEspecieDetalles = new ArrayList<>();

			List<InventarioForestalAnexo3DetalleDTO> listInventarioForestalAnexo3DetalleDTO = inventarioCensoForestalDetalleRepository
					.ListarInventarioForestalFustalPermisosDetalle(invd.getIdPlanManejo(), 0, invd.getIdTipoBosque());

			for (InventarioForestalAnexo3DetalleDTO idet : listInventarioForestalAnexo3DetalleDTO) {
				inventarioEspecieDetalles = new ArrayList<>();
				inventarioEspecieDetalle = new InventarioEspecieDTO();
				inventarioEspecieDetalle.setValor("N");
				inventarioEspecieDetalle.setValor10a20(idet.getN10a20());
				inventarioEspecieDetalle.setValor20a30(idet.getN20a30());

				inventarioEspecieDetalle.setValorSuma(
						(inventarioEspecieDetalle.getValor10a20().add(inventarioEspecieDetalle.getValor20a30()))
								.setScale(2, RoundingMode.HALF_UP));
				inventarioEspecieDetalle.setValorTotalTipobosque(
						(inventarioEspecieDetalle.getValorSuma().multiply(invd.getAreaTipoBosque())).setScale(2,
								RoundingMode.HALF_UP));

				sumaTotalN10a20VP = sumaTotalN10a20VP.add(inventarioEspecieDetalle.getValor10a20());
				sumaTotalN20a30VP = sumaTotalN20a30VP.add(inventarioEspecieDetalle.getValor20a30());

				sumaTotalNHAVP = sumaTotalNHAVP.add(inventarioEspecieDetalle.getValorSuma());
				sumaTotalNTipoBosqueVP = sumaTotalNTipoBosqueVP.add(inventarioEspecieDetalle.getValorTotalTipobosque());

				inventarioEspecieDetalles.add(inventarioEspecieDetalle);

				inventarioEspecieDetalle = new InventarioEspecieDTO();
				inventarioEspecieDetalle.setValor("AB m2");
				inventarioEspecieDetalle.setValor10a20(idet.getAb10a20());
				inventarioEspecieDetalle.setValor20a30(idet.getAb20a30());

				inventarioEspecieDetalle.setValorSuma(
						(inventarioEspecieDetalle.getValor10a20().add(inventarioEspecieDetalle.getValor20a30()))
								.setScale(3, RoundingMode.HALF_UP));
				inventarioEspecieDetalle.setValorTotalTipobosque(
						(inventarioEspecieDetalle.getValorSuma().multiply(invd.getAreaTipoBosque())).setScale(3,
								RoundingMode.HALF_UP));

				sumaTotalAB10a20VP = sumaTotalAB10a20VP.add(inventarioEspecieDetalle.getValor10a20());
				sumaTotalAB20a30VP = sumaTotalAB20a30VP.add(inventarioEspecieDetalle.getValor20a30());

				sumaTotalABHAVP = sumaTotalABHAVP.add(inventarioEspecieDetalle.getValorSuma());
				sumaTotalABTipoBosqueVP = sumaTotalABTipoBosqueVP
						.add(inventarioEspecieDetalle.getValorTotalTipobosque());

				inventarioEspecieDetalles.add(inventarioEspecieDetalle);

				// inventarioEspecieDetalle= new InventarioEspecieDTO();
				// inventarioEspecieDetalle.setValor("Vp m3");
				// inventarioEspecieDetalle.setValor10a20(idet.getV10a20());
				// inventarioEspecieDetalle.setValor20a30(idet.getV20a30());

				// inventarioEspecieDetalle.setValorSuma((inventarioEspecieDetalle.getValor10a20().add(inventarioEspecieDetalle.getValor20a30())).setScale(3,
				// RoundingMode.HALF_UP));
				// inventarioEspecieDetalle.setValorTotalTipobosque((inventarioEspecieDetalle.getValorSuma().multiply(invd.getAreaTipoBosque())).setScale(3,
				// RoundingMode.HALF_UP));
				// sumaTotalV20a30VP =
				// sumaTotalV20a30VP.add(inventarioEspecieDetalle.getValor20a30());

				// sumaTotalVHAVP = sumaTotalVHAVP.add(inventarioEspecieDetalle.getValorSuma());
				// sumaTotalVTipoBosqueVP =
				// sumaTotalVTipoBosqueVP.add(inventarioEspecieDetalle.getValorTotalTipobosque());

				// inventarioEspecieDetalles.add(inventarioEspecieDetalle);
				idet.setInventarioEspecies(inventarioEspecieDetalles);
				// lstInventarioForestalAnexo3Potencial[a] = this.inventarioForestalAnexo3;
			}

			invd.setListInventarioForestalAnexo3DetalleDTO(listInventarioForestalAnexo3DetalleDTO);
			// System.out.println("listInventarioForestalAnexo3DetalleDTO:
			// "+listInventarioForestalAnexo3DetalleDTO.size());
		}

		sumaTotalN10a20VP = sumaTotalN10a20VP.setScale(2, RoundingMode.HALF_UP);
		sumaTotalN20a30VP = sumaTotalN20a30VP.setScale(2, RoundingMode.HALF_UP);

		sumaTotalAB10a20VP = sumaTotalAB10a20VP.setScale(3, RoundingMode.HALF_UP);
		sumaTotalAB20a30VP = sumaTotalAB20a30VP.setScale(3, RoundingMode.HALF_UP);

		// sumaTotalV10a20VP=sumaTotalV10a20VP.setScale(3, RoundingMode.HALF_UP);
		// sumaTotalV20a30VP=sumaTotalV20a30VP.setScale(3, RoundingMode.HALF_UP);

		sumaTotalNHAVP = sumaTotalNHAVP.setScale(2, RoundingMode.HALF_UP);
		sumaTotalABHAVP = sumaTotalABHAVP.setScale(3, RoundingMode.HALF_UP);
		// sumaTotalVHAVP = sumaTotalVHAVP.setScale(3, RoundingMode.HALF_UP);
		sumaTotalNTipoBosqueVP = sumaTotalNTipoBosqueVP.setScale(2, RoundingMode.HALF_UP);
		sumaTotalABTipoBosqueVP = sumaTotalABTipoBosqueVP.setScale(3, RoundingMode.HALF_UP);
		// sumaTotalVTipoBosqueVP = sumaTotalVTipoBosqueVP.setScale(3,
		// RoundingMode.HALF_UP);

		// inventarioForestalAnexo3 = new InventarioForestalAnexo3Model();
		ResultadoInventarioAnexo3DTO resultadoInventarioAnexo3 = new ResultadoInventarioAnexo3DTO();

		resultadoInventarioAnexo3.setSumaTotalAreaVP(sumaTotalAreaVP);
		resultadoInventarioAnexo3.setSumaTotalTipoBosqueVP(sumaTotalTipoBosqueVP);

		resultadoInventarioAnexo3.setSumaTotalN10a20VP(sumaTotalN10a20VP);
		resultadoInventarioAnexo3.setSumaTotalN20a30VP(sumaTotalN20a30VP);

		resultadoInventarioAnexo3.setSumaTotalAB10a20VP(sumaTotalAB10a20VP);
		resultadoInventarioAnexo3.setSumaTotalAB20a30VP(sumaTotalAB20a30VP);

		// resultadoInventarioAnexo3.setSumaTotalV10a20VP(sumaTotalV10a20VP);
		// resultadoInventarioAnexo3.setSumaTotalV20a30VP(sumaTotalV20a30VP);

		resultadoInventarioAnexo3.setSumaTotalNHAVP(sumaTotalNHAVP);
		resultadoInventarioAnexo3.setSumaTotalABHAVP(sumaTotalABHAVP);
		// resultadoInventarioAnexo3.setSumaTotalVHAVP(sumaTotalVHAVP);
		resultadoInventarioAnexo3.setSumaTotalNTipoBosqueVP(sumaTotalNTipoBosqueVP);
		resultadoInventarioAnexo3.setSumaTotalABTipoBosqueVP(sumaTotalABTipoBosqueVP);
		// resultadoInventarioAnexo3.setSumaTotalVTipoBosqueVP(sumaTotalVTipoBosqueVP);

		resultadoInventarioAnexo3.setInventarioForestalAnexo3(lstInventarioForestalAnexo3);
		result.setItem(resultadoInventarioAnexo3);
		result.setIsSuccess(true);
		result.setMessage("Se lista la información correctamente.");
		return result;

	}
	// FIN PERMISOS

	@Override
	public ResultEntity recursosForestalesMaderables(Integer idPlanManejo, String tipoGeometria, String tipoPlan)
			throws Exception {
		ResultEntity result = new ResultEntity();
		boolean validarSinParcela = false;
		RecursosForestalesMaderablesDTO recursosforestales = new RecursosForestalesMaderablesDTO();
		List<RecursosForestalesMaderablesParcelaDTO> recursosforestalesParcelas = new ArrayList<>();
		if (tipoPlan != null && tipoPlan.equals("PMFIC")) {
			validarSinParcela = this.repositorioPlanManejoGeometria.validarExistenciaTipoGeometria(idPlanManejo,
					tipoGeometria);
		}
		if (validarSinParcela) {
			recursosforestales = inventarioCensoForestalDetalleRepository
					.recursosForestalesMaderablesResumenSinParcela(idPlanManejo, "TPAREAUMF");
			recursosforestalesParcelas = inventarioCensoForestalDetalleRepository
					.recursosForestalesMaderablesSinParcela(idPlanManejo);
		} else {
			recursosforestales = inventarioCensoForestalDetalleRepository
					.recursosForestalesMaderablesResumen(idPlanManejo, tipoGeometria);
			recursosforestalesParcelas = inventarioCensoForestalDetalleRepository
					.recursosForestalesMaderables(idPlanManejo);
		}
		List<RecursosForestalesMaderablesEspecieDTO> recursosParcelaEspecies = new ArrayList<>();
		RecursosForestalesMaderablesEspecieDTO recursoParcelaEspecie = new RecursosForestalesMaderablesEspecieDTO();
		for (RecursosForestalesMaderablesParcelaDTO invd : recursosforestalesParcelas) {
			BigDecimal totalN30a40 = BigDecimal.valueOf(0);
			BigDecimal totalN40a50 = BigDecimal.valueOf(0);
			BigDecimal totalN50a60 = BigDecimal.valueOf(0);
			BigDecimal totalN60a70 = BigDecimal.valueOf(0);
			BigDecimal totalN70a80 = BigDecimal.valueOf(0);
			BigDecimal totalN80a90 = BigDecimal.valueOf(0);
			BigDecimal totalN90amas = BigDecimal.valueOf(0);
			BigDecimal totalNtotaArboles = BigDecimal.valueOf(0);
			BigDecimal totalNtotalArbolesHa = BigDecimal.valueOf(0);
			BigDecimal totalV30a40 = BigDecimal.valueOf(0);
			BigDecimal totalV40a50 = BigDecimal.valueOf(0);
			BigDecimal totalV50a60 = BigDecimal.valueOf(0);
			BigDecimal totalV60a70 = BigDecimal.valueOf(0);
			BigDecimal totalV70a80 = BigDecimal.valueOf(0);
			BigDecimal totalV80a90 = BigDecimal.valueOf(0);
			BigDecimal totalV90amas = BigDecimal.valueOf(0);
			BigDecimal totalVtotalVolumen = BigDecimal.valueOf(0);
			BigDecimal totalVtotalVolumenHa = BigDecimal.valueOf(0);

			List<RecursosForestalesMaderablesParcelaDetalleDTO> recursosForestalesMaderablesParcelaDetalles = inventarioCensoForestalDetalleRepository
					.recursosForestalesMaderablesDetalle(invd.getIdPlanManejo(), invd.getIdParcela(),
							invd.getAreaParcela());
			for (RecursosForestalesMaderablesParcelaDetalleDTO parcelaDetalle : recursosForestalesMaderablesParcelaDetalles) {
				/*
				 * recursoParcelaEspecie = new RecursosForestalesMaderablesEspecieDTO();
				 * recursoParcelaEspecie.setValor("N");
				 * recursoParcelaEspecie.setValor30a40(BigDecimal.valueOf(parcelaDetalle.
				 * getN30a40()));
				 * recursoParcelaEspecie.setValor40a50(BigDecimal.valueOf(parcelaDetalle.
				 * getN40a50()));
				 * recursoParcelaEspecie.setValor50a60(BigDecimal.valueOf(parcelaDetalle.
				 * getN50a60()));
				 * recursoParcelaEspecie.setValor60a70(BigDecimal.valueOf(parcelaDetalle.
				 * getN60a70()));
				 * recursoParcelaEspecie.setValor70a80(BigDecimal.valueOf(parcelaDetalle.
				 * getN70a80()));
				 * recursoParcelaEspecie.setValor80a90(BigDecimal.valueOf(parcelaDetalle.
				 * getN80a90()));
				 * recursoParcelaEspecie.setValor90amas(BigDecimal.valueOf(parcelaDetalle.
				 * getN90amas()));
				 * recursoParcelaEspecie.setValorTotal(BigDecimal.valueOf(parcelaDetalle.
				 * getTotalArboles()));
				 * recursoParcelaEspecie.setValorTotalHa(parcelaDetalle.getTotalArbolesHa());
				 */

				totalN30a40 = totalN30a40.add(BigDecimal.valueOf(parcelaDetalle.getN30a40()));
				totalN40a50 = totalN40a50.add(BigDecimal.valueOf(parcelaDetalle.getN40a50()));
				totalN50a60 = totalN50a60.add(BigDecimal.valueOf(parcelaDetalle.getN50a60()));
				totalN60a70 = totalN60a70.add(BigDecimal.valueOf(parcelaDetalle.getN60a70()));
				totalN70a80 = totalN70a80.add(BigDecimal.valueOf(parcelaDetalle.getN70a80()));
				totalN80a90 = totalN80a90.add(BigDecimal.valueOf(parcelaDetalle.getN80a90()));
				totalN90amas = totalN90amas.add(BigDecimal.valueOf(parcelaDetalle.getN80a90()));
				totalNtotaArboles = totalNtotaArboles.add(BigDecimal.valueOf(parcelaDetalle.getTotalArboles()));
				totalNtotalArbolesHa = totalNtotalArbolesHa.add(parcelaDetalle.getTotalArbolesHa());
				recursosParcelaEspecies.add(recursoParcelaEspecie);

				/*
				 * recursoParcelaEspecie = new RecursosForestalesMaderablesEspecieDTO();
				 * recursoParcelaEspecie.setValor("Vc m3");
				 * recursoParcelaEspecie.setValor30a40(parcelaDetalle.getV30a40());
				 * recursoParcelaEspecie.setValor40a50(parcelaDetalle.getV40a50());
				 * recursoParcelaEspecie.setValor50a60(parcelaDetalle.getV50a60());
				 * recursoParcelaEspecie.setValor60a70(parcelaDetalle.getV60a70());
				 * recursoParcelaEspecie.setValor70a80(parcelaDetalle.getV70a80());
				 * recursoParcelaEspecie.setValor80a90(parcelaDetalle.getV80a90());
				 * recursoParcelaEspecie.setValor90amas(parcelaDetalle.getV90amas());
				 * recursoParcelaEspecie.setValorTotal(parcelaDetalle.getTotalVolumen());
				 * recursoParcelaEspecie.setValorTotalHa(parcelaDetalle.getTotalVolumenHa());
				 */

				totalV30a40 = totalV30a40.add(parcelaDetalle.getV30a40());
				totalV40a50 = totalV40a50.add(parcelaDetalle.getV40a50());
				totalV50a60 = totalV50a60.add(parcelaDetalle.getV50a60());
				totalV60a70 = totalV60a70.add(parcelaDetalle.getV60a70());
				totalV70a80 = totalV70a80.add(parcelaDetalle.getV70a80());
				totalV80a90 = totalV80a90.add(parcelaDetalle.getV80a90());
				totalV90amas = totalV90amas.add(parcelaDetalle.getV90amas());
				totalVtotalVolumen = totalVtotalVolumen.add(parcelaDetalle.getTotalVolumen());
				totalVtotalVolumenHa = totalVtotalVolumenHa.add(parcelaDetalle.getTotalVolumenHa());
				// recursosParcelaEspecies.add(recursoParcelaEspecie);

				// parcelaDetalle.setRecursosForestalesMaderablesEspecies(recursosParcelaEspecies);
			}
			invd.setTotalN30a40(totalN30a40);
			invd.setTotalN40a50(totalN40a50);
			invd.setTotalN50a60(totalN50a60);
			invd.setTotalN60a70(totalN60a70);
			invd.setTotalN70a80(totalN70a80);
			invd.setTotalN80a90(totalN80a90);
			invd.setTotalN90amas(totalN90amas);
			invd.setTotalNarboles(totalNtotaArboles);
			invd.setTotalNarbolesHa(totalNtotalArbolesHa);

			invd.setTotalV30a40(totalV30a40);
			invd.setTotalV40a50(totalV40a50);
			invd.setTotalV50a60(totalV50a60);
			invd.setTotalV60a70(totalV60a70);
			invd.setTotalV70a80(totalV70a80);
			invd.setTotalV80a90(totalV80a90);
			invd.setTotalV90amas(totalV90amas);
			invd.setTotalVolumen(totalVtotalVolumen);
			invd.setTotalVolumenHa(totalVtotalVolumenHa);
			invd.setRecursosForestalesMaderablesParcelaDetalles(recursosForestalesMaderablesParcelaDetalles);
		}
		recursosforestales.setRecursosForestalesMaderablesParcelas(recursosforestalesParcelas);
		result.setItem(recursosforestales);
		result.setIsSuccess(true);
		result.setMessage("Se lista la información correctamente.");
		return result;
	}

	@Override
	public ResultClassEntity listarEspeciesProtegerPorPlanManejo(Integer idPlanManejo, String tipoRegistro)
			throws Exception {
		return inventarioCensoForestalDetalleRepository.listarEspeciesProtegerPorPlanManejo(idPlanManejo, tipoRegistro);
	}

	@Override
	public ResultClassEntity listarEspeciesManejarPorPlanManejo(Integer idPlanManejo, String tipoRegistro)
			throws Exception {
		return inventarioCensoForestalDetalleRepository.listarEspeciesManejarPorPlanManejo(idPlanManejo, tipoRegistro);
	}

	@Override
	public ResultEntity GuardarInventarioCensoForestalDetalle(MultipartFile file, Integer idPlanManejo,
			Integer idUsuario, InventarioCensoForestalValidarRequest validacionesDto, String tipoPlan)
			throws Exception {
		ResultEntity result = new ResultEntity();
		List<InventarioCensoForestalDetalleEntity> listCensoForestal = new ArrayList<>();
		InventarioCensoForestalDetalleEntity inventarioCensoForestalDetalleEntity;

		ResultClassEntity<Integer> responseArchivo = new ResultClassEntity();
		String TipoDocumento = "TDOCINVEN";
		String codigo = "RUTCACONPGMF";
		try {
			responseArchivo = archivoService.registrarArchivoGeneralCod(file, idUsuario, TipoDocumento, codigo);
			log.info("InventarioCensoForestalDetalleServiceImpl - CargarArchivoGeneralCod: "
					+ responseArchivo.getCodigo(), "Proceso realizado correctamente");
		} catch (Exception e) {
			result.setIsSuccess(false);
			result.setMessage("Ocurrió un error. " + e.getMessage());
			log.error("InventarioCensoForestalDetalleServiceImpl - CargarArchivoGeneralCod", e.getMessage());
			return result;
		}

		int filaCelda = 1;
		try {

			File_Util fl = new File_Util();
			int fila = 0;
			int validate = 0;
			if (validacionesDto == null)
				validacionesDto = new InventarioCensoForestalValidarRequest();

			validacionesDto.setResultadoFinal(true);
			String nombreHoja = "Inventario";
			// List<ArrayList<String>> listaExcelCabecera= fl.getExcel(file, nombreHoja,
			// numeroFilaCabecera, 1);
			// CensoForestalDetalleEntity tempotal = new CensoForestalDetalleEntity();
			Integer idUsuarioRegistroWeb = 0;
			// Integer
			// idPlanManejo=Integer.parseInt(tempotal.cadenaRetificadaEnteros(""+listaExcelCabecera.get(0).get(2).trim()));
			// System.out.println("idPlanDeManejo
			// "+tempotal.cadenaRetificadaEnteros(""+listaExcelCabecera.get(0).get(2)));
			// System.out.println("tipoCensoForestal "+ listaExcelCabecera.get(0).get(2));
			// Integer
			// idPlanDeManejo=Integer.parseInt(tempotal.cadenaRetificadaEnteros(""+listaExcelCabecera.get(0).get(2)));
			// String tipoCensoForestal=""+ listaExcelCabecera.get(0).get(2);
			int numeroFila = 2;
			List<ArrayList<String>> listaExcel = fl.getExcelOne(file, nombreHoja, numeroFila, 1);
			java.text.DateFormat fecha = new java.text.SimpleDateFormat("yyyyMMddHHmmss");
			String codigofecha = "" + fecha.format(new java.util.Date());
			String mensaje = "";
			// filaCelda=numeroFila;
			InventarioCensoForestalEntity inventario = new InventarioCensoForestalEntity();
			if (responseArchivo.getSuccess()) {
				inventario.setIdArchivo(responseArchivo.getCodigo());
			} else {
				inventario.setIdArchivo(null);
			}
			inventario.setIdInvenCensoForestal(0);
			inventario.setCodigoGeneral(tipoPlan);
			inventario.setIdPlanManejo(idPlanManejo);
			inventario.setSubCodigoGeneral("TCENINV");
			inventario.setIdUsuarioRegistro(idUsuario);
			inventario.setCodigoMetodocarga('P');
			ResultEntity responseCenso = new ResultEntity();
			responseCenso = inventarioCensoForestalDetalleRepository.GuardarInvenCensoFore(inventario);
			System.out.println("---::: " + responseCenso.getCodigo());

			for (ArrayList obj : listaExcel) {
				fila++;
				if (obj.get(0) == null || obj.get(0).equals(""))
					break;

				inventarioCensoForestalDetalleEntity = new InventarioCensoForestalDetalleEntity();
				// System.out.println("censoFo gg ");
				inventarioCensoForestalDetalleEntity.setIdInventarioCensoForestal(responseCenso.getCodigo());
				inventarioCensoForestalDetalleEntity.setCorrelativo(("" + obj.get(0)).isEmpty() ? null
						: Integer.parseInt(inventarioCensoForestalDetalleEntity.corrigeEntero("" + obj.get(0))));
				inventarioCensoForestalDetalleEntity
						.setTipoBosque(("" + obj.get(2)).isEmpty() ? null : "" + obj.get(2));
				inventarioCensoForestalDetalleEntity.setParcela(("" + obj.get(3)).isEmpty() ? null
						: "" + inventarioCensoForestalDetalleEntity.corrigeEntero("" + obj.get(3)));
				// : Integer.parseInt(
				// inventarioCensoForestalDetalleEntity.cadenaRetificadaEnteros("" +
				// obj.get(3))));
				inventarioCensoForestalDetalleEntity.setUnidadTrabajo(("" + obj.get(4)).isEmpty() ? null
						: "" + inventarioCensoForestalDetalleEntity.corrigeEntero("" + obj.get(4)));
				// : Integer.parseInt(
				// inventarioCensoForestalDetalleEntity.cadenaRetificadaEnteros("" +
				// obj.get(4))));
				inventarioCensoForestalDetalleEntity
						.setNumeroArbol(("" + obj.get(5)).isEmpty() ? null : "" + obj.get(5));
				// :
				// Double.parseDouble(inventarioCensoForestalDetalleEntity.cadenaRetificadaEnteros(""+obj.get(5))));
				inventarioCensoForestalDetalleEntity.setArbolesHa(null);
				inventarioCensoForestalDetalleEntity
						.setNombreCientifico(("" + obj.get(6)).isEmpty() ? null : "" + obj.get(6));
				inventarioCensoForestalDetalleEntity.setIdNombreCientifico(("" + obj.get(7)).isEmpty() ? null
						: Integer.parseInt(
								inventarioCensoForestalDetalleEntity.cadenaRetificadaEnteros("" + obj.get(7))));
				inventarioCensoForestalDetalleEntity
						.setNombreComun(("" + obj.get(8)).isEmpty() ? null : "" + obj.get(8));
				inventarioCensoForestalDetalleEntity.setIdNombreComun(("" + obj.get(9)).isEmpty() ? null
						: Integer.parseInt(
								inventarioCensoForestalDetalleEntity.cadenaRetificadaEnteros("" + obj.get(9))));
				inventarioCensoForestalDetalleEntity
						.setNombreNativo(("" + obj.get(10)).isEmpty() ? null : "" + obj.get(10));
				inventarioCensoForestalDetalleEntity.setFamilia(("" + obj.get(11)).isEmpty() ? null : "" + obj.get(11));
				inventarioCensoForestalDetalleEntity
						.setDmc(("" + obj.get(13)).isEmpty() ? null : Double.parseDouble("" + obj.get(12)));
				inventarioCensoForestalDetalleEntity
						.setDap(("" + obj.get(13)).isEmpty() ? null : Double.parseDouble("" + obj.get(13)));
				inventarioCensoForestalDetalleEntity
						.setAlturaComercial(("" + obj.get(14)).isEmpty() ? null : Double.parseDouble("" + obj.get(14)));
				inventarioCensoForestalDetalleEntity
						.setAlturaTotal(("" + obj.get(15)).isEmpty() ? null : Double.parseDouble("" + obj.get(15)));
				inventarioCensoForestalDetalleEntity
						.setFactorForma(("" + obj.get(16)).isEmpty() ? null : Double.parseDouble("" + obj.get(16)));
				inventarioCensoForestalDetalleEntity
						.setCodigoCalidadFuste(("" + obj.get(17)).isEmpty() ? null
								: inventarioCensoForestalDetalleEntity.corrigeEntero("" + obj.get(17)));
				inventarioCensoForestalDetalleEntity
						.setCalidadFuste(("" + obj.get(18)).isEmpty() ? null : ("" + obj.get(18)).trim());
				inventarioCensoForestalDetalleEntity.setIdCategoriaVegetacion(("" + obj.get(19)).isEmpty() ? null
						: Integer.parseInt(
								inventarioCensoForestalDetalleEntity.cadenaRetificadaEnteros("" + obj.get(19))));
				inventarioCensoForestalDetalleEntity
						.setCategoriaVegetacion(("" + obj.get(20)).isEmpty() ? null : ("" + obj.get(20)).trim());
				/*
				 * if (inventarioCensoForestalDetalleEntity.getFactorForma() == null) {
				 * validate = 1;
				 * mensaje = "El factor forma es requerido para el cálculo de volumen";
				 * break;
				 * }
				 */
				// Double volumentHa = 0.7854 * inventarioCensoForestalDetalleEntity.getDap() *
				// inventarioCensoForestalDetalleEntity.getAlturaComercial() *
				// inventarioCensoForestalDetalleEntity.getFactorForma();
				// inventarioCensoForestalDetalleEntity.setVolumenHa(volumentHa);
				// Double areaBasal = 0.7854 * inventarioCensoForestalDetalleEntity.getDap();
				// inventarioCensoForestalDetalleEntity.setAreaBasal(areaBasal);
				// inventarioCensoForestalDetalleEntity.setArbolesHa(null);
				// inventarioCensoForestalDetalleEntity.setVolumenHa(null);
				inventarioCensoForestalDetalleEntity.setIdUsuarioRegistro(idUsuario);

				// censoForestalDetalleEntity = censoForestalDetalleEntity.transform(4326);
				// System.out.println("---------------------------------------------------------------------------");
				// System.out.println("censoForestalDetalleEntity
				// "+censoForestalDetalleEntity.toString());
				/*
				 * if (!("" + obj.get(13)).isEmpty() && Double.parseDouble("" + obj.get(13)) >
				 * 200) {
				 * mensaje = mensaje + "El DAP no puede ser mayor a 2 metros, fila: " +
				 * filaCelda;
				 * }
				 * if (!("" + obj.get(14)).isEmpty() && Double.parseDouble("" + obj.get(14)) >
				 * 25) {
				 * mensaje = mensaje +
				 * "La altura comercial no puede ser mayor a 25 metros, fila: " + filaCelda;
				 * }
				 * if (!("" + obj.get(14)).isEmpty() && Double.parseDouble("" + obj.get(14)) >
				 * 35) {
				 * validate = 1;
				 * mensaje = mensaje +
				 * "La altura comercial no puede ser mayor a 35 metros, fila: " + filaCelda;
				 * //break;
				 * }
				 * if (!("" + obj.get(15)).isEmpty() && Double.parseDouble("" + obj.get(15)) >=
				 * 50) {
				 * validate = 1;
				 * mensaje = mensaje + "La altura total no puede ser mayor a 50 metros, fila: "
				 * + filaCelda;
				 * //break;
				 * }
				 */

				/** VALIDACIONES INICIO **/
				if (obj.get(0) != null && !obj.get(0).equals("")) {
					if (inventarioCensoForestalDetalleEntity.getCalidadFuste() != null) {
						if (!validacionesDto.getCalidadFustes()
								.contains(inventarioCensoForestalDetalleEntity.getCalidadFuste())) {
							validacionesDto.getCalidadFustesIncorrectos()
									.add(inventarioCensoForestalDetalleEntity.getCorrelativo().toString());
							validacionesDto.setResultadoFinal(false);
						}
					} else {
						validacionesDto.getCalidadFustesIncorrectos()
								.add(inventarioCensoForestalDetalleEntity.getCorrelativo().toString());
						validacionesDto.setResultadoFinal(false);
					}
					if (inventarioCensoForestalDetalleEntity.getCodigoCalidadFuste() != null) {
						if (!validacionesDto.getIdCalidadFustes()
								.contains(inventarioCensoForestalDetalleEntity.getCodigoCalidadFuste())) {
							validacionesDto.getIdCalidadFustesIncorrectos()
									.add(inventarioCensoForestalDetalleEntity.getCorrelativo().toString());
							validacionesDto.setResultadoFinal(false);
						}
					} else {
						validacionesDto.getIdCalidadFustesIncorrectos()
								.add(inventarioCensoForestalDetalleEntity.getCorrelativo().toString());
						validacionesDto.setResultadoFinal(false);
					}
					if (inventarioCensoForestalDetalleEntity.getCategoriaVegetacion() != null) {
						if (!validacionesDto.getCategoriaVegetacions()
								.contains(inventarioCensoForestalDetalleEntity.getCategoriaVegetacion())) {
							validacionesDto.getCategoriaVegetacionesIncorrectos()
									.add(inventarioCensoForestalDetalleEntity.getCorrelativo().toString());
							validacionesDto.setResultadoFinal(false);
						}
					} else {
						validacionesDto.getCategoriaVegetacionesIncorrectos()
								.add(inventarioCensoForestalDetalleEntity.getCorrelativo().toString());
						validacionesDto.setResultadoFinal(false);
					}
					if (inventarioCensoForestalDetalleEntity.getIdCategoriaVegetacion() != null) {
						if (!validacionesDto.getIdCategoriaVegetacions()
								.contains(inventarioCensoForestalDetalleEntity.getIdCategoriaVegetacion().toString())) {
							validacionesDto.getIdCategoriaVegetacionesIncorrectos()
									.add(inventarioCensoForestalDetalleEntity.getCorrelativo().toString());
							validacionesDto.setResultadoFinal(false);
						}
					} else {
						validacionesDto.getIdCategoriaVegetacionesIncorrectos()
								.add(inventarioCensoForestalDetalleEntity.getCorrelativo().toString());
						validacionesDto.setResultadoFinal(false);
					}

					if (inventarioCensoForestalDetalleEntity.getDap() != null) {
						if (inventarioCensoForestalDetalleEntity.getDap() > 200) {
							System.out.println("MAYO DAP: " + inventarioCensoForestalDetalleEntity.getDap());
							validacionesDto.getDapMayores()
									.add(inventarioCensoForestalDetalleEntity.getCorrelativo().toString());
							validacionesDto.setResultadoFinal(false);
						}
					} else {
						validacionesDto.getNullDap()
								.add(inventarioCensoForestalDetalleEntity.getCorrelativo().toString());
						validacionesDto.setResultadoFinal(false);
					}

					if (inventarioCensoForestalDetalleEntity.getAlturaComercial() != null) {
						if (inventarioCensoForestalDetalleEntity.getAlturaComercial() > 35) {
							validacionesDto.getAlturaComercialmayores()
									.add(inventarioCensoForestalDetalleEntity.getCorrelativo().toString());
							validacionesDto.setAlertResultadoFinal(false);
						}
					} else {
						validacionesDto.getNullAlturacomercial()
								.add(inventarioCensoForestalDetalleEntity.getCorrelativo().toString());
						validacionesDto.setResultadoFinal(false);
					}

					if (inventarioCensoForestalDetalleEntity.getFactorForma() > 0) {

					} else {
						validacionesDto.getNullFactorForma()
								.add(inventarioCensoForestalDetalleEntity.getCorrelativo().toString());
						validacionesDto.setResultadoFinal(false);
					}

					if (inventarioCensoForestalDetalleEntity.getIdNombreCientifico() > 0) {

					} else {
						validacionesDto.getIdCientificosIncorrectos()
								.add(inventarioCensoForestalDetalleEntity.getCorrelativo().toString());
						validacionesDto.setResultadoFinal(false);
					}

					if (inventarioCensoForestalDetalleEntity.getIdNombreComun() >= 0) {

					} else {
						validacionesDto.getIdComunesIncorrectos()
								.add(inventarioCensoForestalDetalleEntity.getCorrelativo().toString());
						validacionesDto.setResultadoFinal(false);
					}

					/*
					 * if (Number(unidadRegistro) > 0 || unidadRegistro == undefined ||
					 * unidadRegistro == null || unidadRegistro == '') {
					 * 
					 * } else {
					 * txUnidadRegistro = txUnidadRegistro + numero + ", ";
					 * resultadoFinal = false;
					 * }
					 */

				}
				/** VALIDACIONES FIN **/

				listCensoForestal.add(inventarioCensoForestalDetalleEntity);
				filaCelda++;
			}

			if (validacionesDto.getResultadoFinal() == true && listCensoForestal.size() > 0) {
				ResultEntity responseListaCenso = new ResultEntity<>();
				// responseListaCenso=RegistrarIndividualCensoForestalDetalle(listCensoForestal);
				responseListaCenso = inventarioCensoForestalDetalleRepository
						.GuardarInventarioCensoForestalDetalleType(listCensoForestal, idPlanManejo);
				// if(responseListaCenso.getData()!=null && responseListaCenso.getSuccess() &&
				// responseListaCenso.getData().toString().contains("Se registró la linea con
				// exito.")){
				System.out.println("SERVICE : " + responseListaCenso.getIsSuccess());
				if (responseListaCenso.getIsSuccess()) {
					// result.setData(listCensoForestal);
					if (mensaje.equals("")) {
						mensaje = "El inventario se registró correctamente.";
					} else {
						mensaje = "El inventario se registró correctamente, con las siguientes alertas; " + mensaje;
					}
					result.setIsSuccess(true);
					result.setItem(validacionesDto);
					result.setMessage(mensaje);
					inventarioCensoForestalDetalleRepository.inventarioCensoCalcular(idPlanManejo,
							responseCenso.getCodigo());
				} else {
					result.setIsSuccess(false);
					result.setItem(validacionesDto);
					result.setMessage(
							"No se registro el Inventario, revise los datos ingresados, elimine el archivo y cargue nuevamente.");
				}
			} else {
				result.setIsSuccess(false);
				result.setItem(validacionesDto);
				result.setMessage(
						"Se alertaron datos que requieren ser subsanados, revise los datos ingresados, elimine el archivo y cargue nuevamente.");
				return result;
			}

		} catch (QueryTimeoutException e) {
			// Handle the timeout exception
			result.setIsSuccess(false);
			result.setMessage("Ocurrió un error. " + e.getMessage());
			log.error(
					"InventarioCensoForestalDetalleServiceImpl - GuardarInventarioCensoForestalDetalle QueryTimeoutException:"
							+ e.getMessage());
		} catch (Exception e) {
			result.setIsSuccess(false);
			result.setMessage("Ocurrió un error. " + e.getMessage());
			log.error("InventarioCensoForestalDetalleServiceImpl - GuardarInventarioCensoForestalDetalle Exception: "
					+ e.getMessage());
		} /*
			 * catch (QueryTimeoutException e) { //Handle the timeout exception }
			 */
		return result;
	}

	@Override
	public ResultEntity guardarInventarioCensoForestalDetalleNuevo(MultipartFile file, Integer idPlanManejo,
			Integer idUsuario, InventarioCensoForestalValidarRequest validacionesDto, String tipoPlan)
			throws Exception {
		ResultEntity result = new ResultEntity();
		List<InventarioForestalEntity.InventarioForestalDetalleEntity> listCensoForestal = new ArrayList<>();
		InventarioForestalEntity.InventarioForestalDetalleEntity inventarioCensoForestalDetalleEntity;

		ResultClassEntity<Integer> responseArchivo = new ResultClassEntity();
		String TipoDocumento = "TDOCINVEN";
		String codigo = "RUTCACONPGMF";
		TransactionDefinition definition = null;
		TransactionStatus status = null;
		try {
			responseArchivo = archivoService.registrarArchivoGeneralCod(file, idUsuario, TipoDocumento, codigo);
			log.info("InventarioCensoForestalDetalleServiceImpl - CargarArchivoGeneralCod: "
					+ responseArchivo.getCodigo(), "Proceso realizado correctamente");
		} catch (Exception e) {
			result.setIsSuccess(false);
			result.setMessage("Ocurrió un error. " + e.getMessage());
			log.error("InventarioCensoForestalDetalleServiceImpl - CargarArchivoGeneralCod", e.getMessage());
			return result;
		}

		int filaCelda = 1;
		try {

			File_Util fl = new File_Util();
			int fila = 0;
			int validate = 0;
			validacionesDto.setResultadoFinal(true);
			String nombreHoja = "Inventario";
			// List<ArrayList<String>> listaExcelCabecera= fl.getExcel(file, nombreHoja,
			// numeroFilaCabecera, 1);
			// CensoForestalDetalleEntity tempotal = new CensoForestalDetalleEntity();
			Integer idUsuarioRegistroWeb = 0;
			// Integer
			// idPlanManejo=Integer.parseInt(tempotal.cadenaRetificadaEnteros(""+listaExcelCabecera.get(0).get(2).trim()));
			// System.out.println("idPlanDeManejo
			// "+tempotal.cadenaRetificadaEnteros(""+listaExcelCabecera.get(0).get(2)));
			// System.out.println("tipoCensoForestal "+ listaExcelCabecera.get(0).get(2));
			// Integer
			// idPlanDeManejo=Integer.parseInt(tempotal.cadenaRetificadaEnteros(""+listaExcelCabecera.get(0).get(2)));
			// String tipoCensoForestal=""+ listaExcelCabecera.get(0).get(2);
			int numeroFila = 2;
			List<ArrayList<String>> listaExcel = fl.getExcelOne(file, nombreHoja, numeroFila, 1);
			java.text.DateFormat fecha = new java.text.SimpleDateFormat("yyyyMMddHHmmss");
			String codigofecha = "" + fecha.format(new java.util.Date());
			String mensaje = "";
			// filaCelda=numeroFila;
			InventarioCensoForestalEntity inventario = new InventarioCensoForestalEntity();
			if (responseArchivo.getSuccess()) {
				inventario.setIdArchivo(responseArchivo.getCodigo());
			} else {
				inventario.setIdArchivo(null);
			}
			inventario.setIdInvenCensoForestal(0);
			inventario.setCodigoGeneral("PGMF");
			inventario.setIdPlanManejo(idPlanManejo);
			inventario.setSubCodigoGeneral("TCENINV");
			inventario.setIdUsuarioRegistro(idUsuario);
			inventario.setCodigoMetodocarga('P');
			ResultEntity responseCenso = new ResultEntity();
			responseCenso = inventarioCensoForestalDetalleRepository.GuardarInvenCensoFore(inventario);
			System.out.println("---::: " + responseCenso.getCodigo());

			for (ArrayList obj : listaExcel) {
				fila++;
				if (obj.get(0) == null || obj.get(0).equals(""))
					break;

				inventarioCensoForestalDetalleEntity = new InventarioForestalEntity.InventarioForestalDetalleEntity();
				// System.out.println("censoFo gg ");
				inventarioCensoForestalDetalleEntity.setIdInventarioCensoForestal(responseCenso.getCodigo());
				inventarioCensoForestalDetalleEntity.setCorrelativo(("" + obj.get(0)).isEmpty() ? null
						: Integer.parseInt(inventarioCensoForestalDetalleEntity.corrigeEntero("" + obj.get(0))));
				inventarioCensoForestalDetalleEntity
						.setTipoBosque(("" + obj.get(2)).isEmpty() ? null : "" + obj.get(2));
				inventarioCensoForestalDetalleEntity.setParcela(("" + obj.get(3)).isEmpty() ? null
						: "" + inventarioCensoForestalDetalleEntity.corrigeEntero("" + obj.get(3)));
				// : Integer.parseInt(
				// inventarioCensoForestalDetalleEntity.cadenaRetificadaEnteros("" +
				// obj.get(3))));
				inventarioCensoForestalDetalleEntity.setUnidadTrabajo(("" + obj.get(4)).isEmpty() ? null
						: "" + inventarioCensoForestalDetalleEntity.corrigeEntero("" + obj.get(4)));
				// : Integer.parseInt(
				// inventarioCensoForestalDetalleEntity.cadenaRetificadaEnteros("" +
				// obj.get(4))));
				inventarioCensoForestalDetalleEntity
						.setNumeroArbol(("" + obj.get(5)).isEmpty() ? null : "" + obj.get(5));
				// :
				// Double.parseDouble(inventarioCensoForestalDetalleEntity.cadenaRetificadaEnteros(""+obj.get(5))));
				inventarioCensoForestalDetalleEntity.setAreaArboles(null);
				inventarioCensoForestalDetalleEntity
						.setNombreCientifico(("" + obj.get(6)).isEmpty() ? null : "" + obj.get(6));
				inventarioCensoForestalDetalleEntity.setIdNombreCientifico(("" + obj.get(7)).isEmpty() ? null
						: Integer.parseInt(
								inventarioCensoForestalDetalleEntity.cadenaRetificadaEnteros("" + obj.get(7))));
				inventarioCensoForestalDetalleEntity
						.setNombreComun(("" + obj.get(8)).isEmpty() ? null : "" + obj.get(8));
				inventarioCensoForestalDetalleEntity.setIdNombreComun(("" + obj.get(9)).isEmpty() ? null
						: Integer.parseInt(
								inventarioCensoForestalDetalleEntity.cadenaRetificadaEnteros("" + obj.get(9))));
				inventarioCensoForestalDetalleEntity
						.setNombreNativo(("" + obj.get(10)).isEmpty() ? null : "" + obj.get(10));
				inventarioCensoForestalDetalleEntity.setFamilia(("" + obj.get(11)).isEmpty() ? null : "" + obj.get(11));
				inventarioCensoForestalDetalleEntity
						.setDmc(("" + obj.get(13)).isEmpty() ? null : Double.parseDouble("" + obj.get(12)));
				inventarioCensoForestalDetalleEntity
						.setDap(("" + obj.get(13)).isEmpty() ? null : Double.parseDouble("" + obj.get(13)));
				inventarioCensoForestalDetalleEntity
						.setAlturaComercial(("" + obj.get(14)).isEmpty() ? null : Double.parseDouble("" + obj.get(14)));
				inventarioCensoForestalDetalleEntity
						.setAlturalTotal(("" + obj.get(15)).isEmpty() ? null : Double.parseDouble("" + obj.get(15)));
				inventarioCensoForestalDetalleEntity
						.setFactorForma(("" + obj.get(16)).isEmpty() ? null : Double.parseDouble("" + obj.get(16)));
				inventarioCensoForestalDetalleEntity
						.setCodigoCalidadFuste(("" + obj.get(17)).isEmpty() ? null
								: inventarioCensoForestalDetalleEntity.corrigeEntero("" + obj.get(17)));
				inventarioCensoForestalDetalleEntity
						.setCalidadFuste(("" + obj.get(18)).isEmpty() ? null : ("" + obj.get(18)).trim());
				inventarioCensoForestalDetalleEntity.setIdCategoriaVegetacion(("" + obj.get(19)).isEmpty() ? null
						: Integer.parseInt(
								inventarioCensoForestalDetalleEntity.cadenaRetificadaEnteros("" + obj.get(19))));
				inventarioCensoForestalDetalleEntity
						.setCategoriaVegetacion(("" + obj.get(20)).isEmpty() ? null : ("" + obj.get(20)).trim());
				inventarioCensoForestalDetalleEntity.setIdUsuario(idUsuario);

				List<InventarioForestalEntity> itemsBloque = repositorio2.obtenerBloqueByUM(dataSource, idPlanManejo,
						inventarioCensoForestalDetalleEntity.getParcela());
				if (itemsBloque.size() > 0) {
					if (itemsBloque.get(0).getDetalle().getBloque() != null) {
						inventarioCensoForestalDetalleEntity.setBloque(itemsBloque.get(0).getDetalle().getBloque());
					}
				}
				/** VALIDACIONES INICIO **/
				if (obj.get(0) != null && !obj.get(0).equals("")) {
					if (inventarioCensoForestalDetalleEntity.getCalidadFuste() != null) {
						if (!validacionesDto.getCalidadFustes()
								.contains(inventarioCensoForestalDetalleEntity.getCalidadFuste())) {
							validacionesDto.getCalidadFustesIncorrectos()
									.add(inventarioCensoForestalDetalleEntity.getCorrelativo().toString());
							validacionesDto.setResultadoFinal(false);
						}
					} else {
						validacionesDto.getCalidadFustesIncorrectos()
								.add(inventarioCensoForestalDetalleEntity.getCorrelativo().toString());
						validacionesDto.setResultadoFinal(false);
					}
					if (inventarioCensoForestalDetalleEntity.getCodigoCalidadFuste() != null) {
						if (!validacionesDto.getIdCalidadFustes()
								.contains(inventarioCensoForestalDetalleEntity.getCodigoCalidadFuste())) {
							validacionesDto.getIdCalidadFustesIncorrectos()
									.add(inventarioCensoForestalDetalleEntity.getCorrelativo().toString());
							validacionesDto.setResultadoFinal(false);
						}
					} else {
						validacionesDto.getIdCalidadFustesIncorrectos()
								.add(inventarioCensoForestalDetalleEntity.getCorrelativo().toString());
						validacionesDto.setResultadoFinal(false);
					}
					if (inventarioCensoForestalDetalleEntity.getCategoriaVegetacion() != null) {
						if (!validacionesDto.getCategoriaVegetacions()
								.contains(inventarioCensoForestalDetalleEntity.getCategoriaVegetacion())) {
							validacionesDto.getCategoriaVegetacionesIncorrectos()
									.add(inventarioCensoForestalDetalleEntity.getCorrelativo().toString());
							validacionesDto.setResultadoFinal(false);
						}
					} else {
						validacionesDto.getCategoriaVegetacionesIncorrectos()
								.add(inventarioCensoForestalDetalleEntity.getCorrelativo().toString());
						validacionesDto.setResultadoFinal(false);
					}
					if (inventarioCensoForestalDetalleEntity.getIdCategoriaVegetacion() != null) {
						if (!validacionesDto.getIdCategoriaVegetacions()
								.contains(inventarioCensoForestalDetalleEntity.getIdCategoriaVegetacion().toString())) {
							validacionesDto.getIdCategoriaVegetacionesIncorrectos()
									.add(inventarioCensoForestalDetalleEntity.getCorrelativo().toString());
							validacionesDto.setResultadoFinal(false);
						}
					} else {
						validacionesDto.getIdCategoriaVegetacionesIncorrectos()
								.add(inventarioCensoForestalDetalleEntity.getCorrelativo().toString());
						validacionesDto.setResultadoFinal(false);
					}

					if (inventarioCensoForestalDetalleEntity.getParcela() != null) {
					} else {
						validacionesDto.getNullUnidadMuestreo()
								.add(inventarioCensoForestalDetalleEntity.getCorrelativo().toString());
						validacionesDto.setResultadoFinal(false);
					}

					if (inventarioCensoForestalDetalleEntity.getDap() != null) {
						if (inventarioCensoForestalDetalleEntity.getDap() > 200) {
							System.out.println("MAYO DAP: " + inventarioCensoForestalDetalleEntity.getDap());
							validacionesDto.getDapMayores()
									.add(inventarioCensoForestalDetalleEntity.getCorrelativo().toString());
							validacionesDto.setResultadoFinal(false);
						}
					} else {
						validacionesDto.getNullDap()
								.add(inventarioCensoForestalDetalleEntity.getCorrelativo().toString());
						validacionesDto.setResultadoFinal(false);
					}

					if (inventarioCensoForestalDetalleEntity.getAlturaComercial() != null) {
						if (inventarioCensoForestalDetalleEntity.getAlturaComercial() >= 35) {
							validacionesDto.getAlturaComercialmayores()
									.add(inventarioCensoForestalDetalleEntity.getCorrelativo().toString());
							/*
							 * if(tipoPlan.equals("PGMF")){
							 * validacionesDto.setAlertResultadoFinal(false);
							 * }else{
							 */
							mensaje = mensaje + "," + filaCelda;

							// validacionesDto.setAlertResultadoFinal(false);
						}
					} else {
						validacionesDto.getNullAlturacomercial()
								.add(inventarioCensoForestalDetalleEntity.getCorrelativo().toString());
						validacionesDto.setResultadoFinal(false);
					}

					if (inventarioCensoForestalDetalleEntity.getFactorForma() > 0) {

					} else {
						validacionesDto.getNullFactorForma()
								.add(inventarioCensoForestalDetalleEntity.getCorrelativo().toString());
						validacionesDto.setResultadoFinal(false);
					}

					if (inventarioCensoForestalDetalleEntity.getIdNombreCientifico() > 0) {

					} else {
						validacionesDto.getIdCientificosIncorrectos()
								.add(inventarioCensoForestalDetalleEntity.getCorrelativo().toString());
						validacionesDto.setResultadoFinal(false);
					}

					if (inventarioCensoForestalDetalleEntity.getIdNombreComun() >= 0) {

					} else {
						validacionesDto.getIdComunesIncorrectos()
								.add(inventarioCensoForestalDetalleEntity.getCorrelativo().toString());
						validacionesDto.setResultadoFinal(false);
					}

				}
				/** VALIDACIONES FIN **/

				listCensoForestal.add(inventarioCensoForestalDetalleEntity);
				filaCelda++;
			}

			if (validacionesDto.getResultadoFinal() == true && listCensoForestal.size() > 0) {

				if (validacionesDto.getAlturaComercialmayores().size() > 0) {
					mensaje = "La altura comercial no puede ser mayor o igual a 35 metros, filas: " + mensaje;
					validacionesDto.setAlertResultadoFinal(false);
				}
				ResultEntity responseListaCenso = new ResultEntity<>();
				// responseListaCenso=RegistrarIndividualCensoForestalDetalle(listCensoForestal);
				long cantidadRegistrados = 0;
				/*
				 * definition = new DefaultTransactionDefinition();
				 * status = this.transactionManager.getTransaction(definition);
				 */
				DMLEntity respuesta2 = this.repositorio2.insertarDetalleInventarioPorLote(this.dataSource, idUsuario,
						listCensoForestal, idPlanManejo);

				cantidadRegistrados = Arrays.stream(respuesta2.getIds()).boxed().collect(Collectors.toList()).stream()
						.filter(t -> t == 1).count();
				/*
				 * if (cantidadRegistrados == listCensoForestal.size())
				 * this.transactionManager.commit(status);
				 * else
				 * this.transactionManager.rollback(status);
				 */
				if (cantidadRegistrados == listCensoForestal.size()) {
					if (mensaje.equals("")) {
						mensaje = "El inventario se registró correctamente.";
					} else {
						mensaje = "El inventario se registró correctamente, con las siguientes alertas; " + mensaje;
						result.setItem(validacionesDto);
					}
					inventarioCensoForestalDetalleRepository.inventarioCensoCalcular(idPlanManejo,
							responseCenso.getCodigo());
					result.setIsSuccess(true);
					result.setMessage(mensaje);
				} else {
					result.setIsSuccess(false);
					result.setItem(validacionesDto);
					result.setMessage("No se registro el Inventario, revise los datos ingresados y cargue nuevamente.");
				}

			} else {
				result.setIsSuccess(false);
				result.setItem(validacionesDto);
				result.setMessage(
						"Se alertaron datos que requieren ser subsanados, revise los datos ingresados y cargue nuevamente.");
				return result;
			}
			result.setCodigo(responseArchivo.getCodigo());

		} catch (QueryTimeoutException e) {
			// Handle the timeout exception
			result.setIsSuccess(false);
			result.setMessage("Ocurrió un error, se esperó mucho tiempo para la ejecución. " + e.getMessage());
			log.error(
					"InventarioCensoForestalDetalleServiceImpl - GuardarInventarioCensoForestalDetalle QueryTimeoutException:"
							+ e.getMessage());
		} catch (Exception e) {
			result.setIsSuccess(false);
			result.setMessage("Ocurrió un error al guardar el inventario. " + e.getMessage());
			log.error("InventarioCensoForestalDetalleServiceImpl - GuardarInventarioCensoForestalDetalle Exception: "
					+ e.getMessage());
		} /*
			 * catch (QueryTimeoutException e) { //Handle the timeout exception }
			 */
		return result;
	}

	@Override
	public ResultEntity guardarInventarioCensoForestalDetalleCNCC(MultipartFile file, Integer idPlanManejo,
			Integer idUsuario, String tipoPlan, InventarioCensoForestalValidarRequest validacionesDto)
			throws Exception {
		ResultEntity result = new ResultEntity();
		List<InventarioForestalEntity.InventarioForestalDetalleEntity> listCensoForestal = new ArrayList<>();
		InventarioForestalEntity.InventarioForestalDetalleEntity inventarioCensoForestalDetalleEntity;

		ResultClassEntity<Integer> responseArchivo = new ResultClassEntity();
		String TipoDocumento = "TDOCINVEN";
		String codigo = "RUTCACONPGMF";
		TransactionDefinition definition = null;
		TransactionStatus status = null;

		int filaCelda = 1;
		try {

			File_Util fl = new File_Util();
			int fila = 0;
			int validate = 0;
			validacionesDto.setResultadoFinal(true);
			String nombreHoja = "Inventario";
			Integer idUsuarioRegistroWeb = 0;
			int numeroFila = 2;
			List<ArrayList<String>> listaExcel = fl.getExcelOne(file, nombreHoja, numeroFila, 1);
			java.text.DateFormat fecha = new java.text.SimpleDateFormat("yyyyMMddHHmmss");
			String codigofecha = "" + fecha.format(new java.util.Date());
			String mensaje = "";
			// filaCelda=numeroFila;

			for (ArrayList obj : listaExcel) {
				fila++;
				if (obj.size() == 0)
					break;

				if (obj.get(0) == null || obj.get(0).equals("")) {
					mensaje = "No se encontró información en la columna N°";
					break;
				}
				if (obj.get(2) == null || obj.get(2).equals("")) {
					mensaje = "No se encontró información en la columna Tipo de bosque";
					break;
				}
				if (obj.get(3) == null || obj.get(3).equals("")) {
					mensaje = "No se encontró información en la columna Unidad de muestreo o Parcela de muestreo";
					break;
				}
				if (obj.get(5) == null || obj.get(5).equals("")) {
					mensaje = "No se encontró información en la columna N° Árbol";
					break;
				}
				if (obj.get(6) == null || obj.get(6).equals("")) {
					mensaje = "No se encontró información en la columna Nombre científico";
					break;
				}
				if (obj.get(7) == null || obj.get(7).equals("")) {
					mensaje = "No se encontró información en la columna NU_IDESPECIE";
					break;
				}
				if (obj.get(8) == null || obj.get(8).equals("")) {
					mensaje = "No se encontró información en la columna Nombre Común";
					break;
				}
				if (obj.get(9) == null || obj.get(9).equals("")) {
					mensaje = "No se encontró información en la columna Código de Nombre Común";
					break;
				}
				if (obj.get(11) == null || obj.get(11).equals("")) {
					mensaje = "No se encontró información en la columna Familia";
					break;
				}
				if (obj.get(12) == null || obj.get(12).equals("")) {
					mensaje = "No se encontró información en la columna DMC";
					break;
				}
				if (obj.get(13) == null || obj.get(13).equals("")) {
					mensaje = "No se encontró información en la columna DAP (cm)";
					break;
				}
				if (obj.get(14) == null || obj.get(14).equals("")) {
					mensaje = "No se encontró información en la columna Altura Comercial (m)";
					break;
				}
				if (obj.get(15) == null || obj.get(15).equals("")) {
					mensaje = "No se encontró información en la columna Altura total (m)";
					break;
				}
				if (obj.get(16) == null || obj.get(16).equals("")) {
					mensaje = "No se encontró información en la columna Factor de forma";
					break;
				}
				if (obj.get(17) == null || obj.get(17).equals("")) {
					mensaje = "No se encontró información en la columna ID Calidad de Fuste";
					break;
				}
				if (obj.get(18) == null || obj.get(18).equals("")) {
					mensaje = "No se encontró información en la columna Calidad de Fuste";
					break;
				}
				if (obj.get(19) == null || obj.get(19).equals("")) {
					mensaje = "No se encontró información en la columna ID  Categoria de vegetación";
					break;
				}
				if (obj.get(20) == null || obj.get(20).equals("")) {
					mensaje = "No se encontró información en la columna Categoria de vegetación";
					break;
				}

				inventarioCensoForestalDetalleEntity = new InventarioForestalEntity.InventarioForestalDetalleEntity();
				// System.out.println("censoFo gg ");

				inventarioCensoForestalDetalleEntity.setCorrelativo(("" + obj.get(0)).isEmpty() ? null
						: Integer.parseInt(inventarioCensoForestalDetalleEntity.corrigeEntero("" + obj.get(0))));
				inventarioCensoForestalDetalleEntity
						.setTipoBosque(("" + obj.get(2)).isEmpty() ? null : "" + obj.get(2));
				inventarioCensoForestalDetalleEntity.setParcela(("" + obj.get(3)).isEmpty() ? null
						: "" + inventarioCensoForestalDetalleEntity.corrigeEntero("" + obj.get(3)));
				// : Integer.parseInt(
				// inventarioCensoForestalDetalleEntity.cadenaRetificadaEnteros("" +
				// obj.get(3))));
				inventarioCensoForestalDetalleEntity.setUnidadTrabajo(("" + obj.get(4)).isEmpty() ? null
						: "" + inventarioCensoForestalDetalleEntity.corrigeEntero("" + obj.get(4)));
				// : Integer.parseInt(
				// inventarioCensoForestalDetalleEntity.cadenaRetificadaEnteros("" +
				// obj.get(4))));
				inventarioCensoForestalDetalleEntity
						.setNumeroArbol(("" + obj.get(5)).isEmpty() ? null : "" + obj.get(5));
				// :
				// Double.parseDouble(inventarioCensoForestalDetalleEntity.cadenaRetificadaEnteros(""+obj.get(5))));
				inventarioCensoForestalDetalleEntity.setAreaArboles(null);
				inventarioCensoForestalDetalleEntity
						.setNombreCientifico(("" + obj.get(6)).isEmpty() ? null : "" + obj.get(6));
				inventarioCensoForestalDetalleEntity.setIdNombreCientifico(("" + obj.get(7)).isEmpty() ? null
						: Integer.parseInt(
								inventarioCensoForestalDetalleEntity.cadenaRetificadaEnteros("" + obj.get(7))));
				inventarioCensoForestalDetalleEntity
						.setNombreComun(("" + obj.get(8)).isEmpty() ? null : "" + obj.get(8));
				inventarioCensoForestalDetalleEntity.setIdNombreComun(("" + obj.get(9)).isEmpty() ? null
						: Integer.parseInt(
								inventarioCensoForestalDetalleEntity.cadenaRetificadaEnteros("" + obj.get(9))));
				inventarioCensoForestalDetalleEntity
						.setNombreNativo(("" + obj.get(10)).isEmpty() ? null : "" + obj.get(10));
				inventarioCensoForestalDetalleEntity.setFamilia(("" + obj.get(11)).isEmpty() ? null : "" + obj.get(11));
				inventarioCensoForestalDetalleEntity
						.setDmc(("" + obj.get(13)).isEmpty() ? null : Double.parseDouble("" + obj.get(12)));
				inventarioCensoForestalDetalleEntity
						.setDap(("" + obj.get(13)).isEmpty() ? null : Double.parseDouble("" + obj.get(13)));
				inventarioCensoForestalDetalleEntity
						.setAlturaComercial(("" + obj.get(14)).isEmpty() ? null : Double.parseDouble("" + obj.get(14)));
				inventarioCensoForestalDetalleEntity
						.setAlturalTotal(("" + obj.get(15)).isEmpty() ? null : Double.parseDouble("" + obj.get(15)));
				inventarioCensoForestalDetalleEntity
						.setFactorForma(("" + obj.get(16)).isEmpty() ? null : Double.parseDouble("" + obj.get(16)));
				inventarioCensoForestalDetalleEntity
						.setCodigoCalidadFuste(("" + obj.get(17)).isEmpty() ? null
								: inventarioCensoForestalDetalleEntity.corrigeEntero("" + obj.get(17)));
				inventarioCensoForestalDetalleEntity
						.setCalidadFuste(("" + obj.get(18)).isEmpty() ? null : ("" + obj.get(18)).trim());
				inventarioCensoForestalDetalleEntity.setIdCategoriaVegetacion(("" + obj.get(19)).isEmpty() ? null
						: Integer.parseInt(
								inventarioCensoForestalDetalleEntity.cadenaRetificadaEnteros("" + obj.get(19))));
				inventarioCensoForestalDetalleEntity
						.setCategoriaVegetacion(("" + obj.get(20)).isEmpty() ? null : ("" + obj.get(20)).trim());
				inventarioCensoForestalDetalleEntity.setIdUsuario(idUsuario);

				/** VALIDACIONES INICIO **/
				if (obj.get(0) != null && !obj.get(0).equals("")) {
					if (inventarioCensoForestalDetalleEntity.getCalidadFuste() != null) {
						if (!validacionesDto.getCalidadFustes()
								.contains(inventarioCensoForestalDetalleEntity.getCalidadFuste())) {
							validacionesDto.getCalidadFustesIncorrectos()
									.add(inventarioCensoForestalDetalleEntity.getCorrelativo().toString());
							validacionesDto.setResultadoFinal(false);
						}
					} else {
						validacionesDto.getCalidadFustesIncorrectos()
								.add(inventarioCensoForestalDetalleEntity.getCorrelativo().toString());
						validacionesDto.setResultadoFinal(false);
					}
					if (inventarioCensoForestalDetalleEntity.getCodigoCalidadFuste() != null) {
						if (!validacionesDto.getIdCalidadFustes()
								.contains(inventarioCensoForestalDetalleEntity.getCodigoCalidadFuste())) {
							validacionesDto.getIdCalidadFustesIncorrectos()
									.add(inventarioCensoForestalDetalleEntity.getCorrelativo().toString());
							validacionesDto.setResultadoFinal(false);
						}
					} else {
						validacionesDto.getIdCalidadFustesIncorrectos()
								.add(inventarioCensoForestalDetalleEntity.getCorrelativo().toString());
						validacionesDto.setResultadoFinal(false);
					}
					if (inventarioCensoForestalDetalleEntity.getCategoriaVegetacion() != null) {
						if (!validacionesDto.getCategoriaVegetacions()
								.contains(inventarioCensoForestalDetalleEntity.getCategoriaVegetacion())) {
							validacionesDto.getCategoriaVegetacionesIncorrectos()
									.add(inventarioCensoForestalDetalleEntity.getCorrelativo().toString());
							validacionesDto.setResultadoFinal(false);
						}
					} else {
						validacionesDto.getCategoriaVegetacionesIncorrectos()
								.add(inventarioCensoForestalDetalleEntity.getCorrelativo().toString());
						validacionesDto.setResultadoFinal(false);
					}
					if (inventarioCensoForestalDetalleEntity.getIdCategoriaVegetacion() != null) {
						if (!validacionesDto.getIdCategoriaVegetacions()
								.contains(inventarioCensoForestalDetalleEntity.getIdCategoriaVegetacion().toString())) {
							validacionesDto.getIdCategoriaVegetacionesIncorrectos()
									.add(inventarioCensoForestalDetalleEntity.getCorrelativo().toString());
							validacionesDto.setResultadoFinal(false);
						}
					} else {
						validacionesDto.getIdCategoriaVegetacionesIncorrectos()
								.add(inventarioCensoForestalDetalleEntity.getCorrelativo().toString());
						validacionesDto.setResultadoFinal(false);
					}

					if (inventarioCensoForestalDetalleEntity.getDap() != null) {
						if (inventarioCensoForestalDetalleEntity.getDap() > 200) {
							validacionesDto.getDapMayores()
									.add(inventarioCensoForestalDetalleEntity.getCorrelativo().toString());
							validacionesDto.setResultadoFinal(false);
						}
					} else {
						validacionesDto.getNullDap()
								.add(inventarioCensoForestalDetalleEntity.getCorrelativo().toString());
						validacionesDto.setResultadoFinal(false);
					}

					if (inventarioCensoForestalDetalleEntity.getAlturaComercial() != null) {
						if (inventarioCensoForestalDetalleEntity.getAlturaComercial() > 35) {
							validacionesDto.getAlturaComercialmayores()
									.add(inventarioCensoForestalDetalleEntity.getCorrelativo().toString());
							validacionesDto.setAlertResultadoFinal(false);
						}
					} else {
						validacionesDto.getNullAlturacomercial()
								.add(inventarioCensoForestalDetalleEntity.getCorrelativo().toString());
						validacionesDto.setResultadoFinal(false);
					}

					if (inventarioCensoForestalDetalleEntity.getFactorForma() > 0) {

					} else {
						validacionesDto.getNullFactorForma()
								.add(inventarioCensoForestalDetalleEntity.getCorrelativo().toString());
						validacionesDto.setResultadoFinal(false);
					}

					if (inventarioCensoForestalDetalleEntity.getIdNombreCientifico() > 0) {

					} else {
						validacionesDto.getIdCientificosIncorrectos()
								.add(inventarioCensoForestalDetalleEntity.getCorrelativo().toString());
						validacionesDto.setResultadoFinal(false);
					}

					if (inventarioCensoForestalDetalleEntity.getIdNombreComun() >= 0) {

					} else {
						validacionesDto.getIdComunesIncorrectos()
								.add(inventarioCensoForestalDetalleEntity.getCorrelativo().toString());
						validacionesDto.setResultadoFinal(false);
					}

				}
				/** VALIDACIONES FIN **/

				listCensoForestal.add(inventarioCensoForestalDetalleEntity);
				filaCelda++;
			}
			if (mensaje.equals("")) {
				if (validacionesDto.getResultadoFinal() == true && listCensoForestal.size() > 0) {
					long cantidadRegistrados = 0;
					definition = new DefaultTransactionDefinition();
					status = this.transactionManager.getTransaction(definition);
					try {
						responseArchivo = archivoService.registrarArchivoGeneralCod(file, idUsuario, TipoDocumento,
								codigo);
						log.info(
								"InventarioCensoForestalDetalleServiceImpl - guardarInventarioCensoForestalDetalleCNCC: "
										+ responseArchivo.getCodigo(),
								"Proceso realizado correctamente");
					} catch (Exception e) {
						result.setIsSuccess(false);
						result.setMessage(
								"Ocurrió un error al cargar el archivo, contacte con el administrador del sistema.");
						log.error(
								"InventarioCensoForestalDetalleServiceImpl - guardarInventarioCensoForestalDetalleCNCC",
								e.getMessage());
						return result;
					}

					InventarioCensoForestalEntity inventario = new InventarioCensoForestalEntity();
					if (responseArchivo.getSuccess()) {
						inventario.setIdArchivo(responseArchivo.getCodigo());
					} else {
						inventario.setIdArchivo(null);
					}
					inventario.setIdInvenCensoForestal(0);
					inventario.setCodigoGeneral(tipoPlan);
					inventario.setIdPlanManejo(idPlanManejo);
					inventario.setSubCodigoGeneral("TCENINV");
					inventario.setIdUsuarioRegistro(idUsuario);
					inventario.setCodigoMetodocarga('P');
					ResultEntity responseCenso = new ResultEntity();
					responseCenso = inventarioCensoForestalDetalleRepository.GuardarInvenCensoFore(inventario);

					for (InventarioForestalEntity.InventarioForestalDetalleEntity item : listCensoForestal) {
						item.setIdInventarioCensoForestal(responseCenso.getCodigo());
					}
					ResultEntity responseListaCenso = new ResultEntity<>();

					DMLEntity respuesta2 = this.repositorio2.insertarDetalleInventarioPorLoteCNCC(this.dataSource,
							idUsuario, listCensoForestal, idPlanManejo);

					cantidadRegistrados = Arrays.stream(respuesta2.getIds()).boxed().collect(Collectors.toList())
							.stream()
							.filter(t -> t == 1).count();
					if (cantidadRegistrados == listCensoForestal.size())
						this.transactionManager.commit(status);
					else
						this.transactionManager.rollback(status);
					if (cantidadRegistrados == listCensoForestal.size()) {
						if (mensaje.equals("")) {
							mensaje = "El inventario se registró correctamente.";
						} else {
							mensaje = "El inventario se registró correctamente, con las siguientes alertas; " + mensaje;
						}
						inventarioCensoForestalDetalleRepository.inventarioCensoCalcular(idPlanManejo,
								responseCenso.getCodigo());
						result.setIsSuccess(true);
						result.setMessage(mensaje);
					} else {
						result.setIsSuccess(false);
						result.setItem(validacionesDto);
						result.setMessage(
								"No se registro el Inventario, revise los datos ingresados y cargue nuevamente.");
					}

				} else {
					result.setIsSuccess(false);
					result.setItem(validacionesDto);
					result.setMessage(
							"Se alertaron datos que requieren ser subsanados, revise los datos ingresados, elimine el archivo y cargue nuevamente.");
					return result;
				}
				result.setCodigo(responseArchivo.getCodigo());
			} else {
				result.setIsSuccess(false);
				result.setMessage(mensaje);
			}
		} catch (QueryTimeoutException e) {
			result.setIsSuccess(false);
			result.setMessage(
					"Ocurrió un error, se esperó mucho tiempo para la ejecución,contacte con el administardor del sistema");
			log.error(
					"InventarioCensoForestalDetalleServiceImpl - guardarInventarioCensoForestalDetalleCNCC QueryTimeoutException:"
							+ e.getMessage());
		} catch (Exception e) {
			result.setIsSuccess(false);
			result.setMessage("Ocurrió un error al guardar el inventario, contacte con el administardor del sistema.");
			log.error(
					"InventarioCensoForestalDetalleServiceImpl - guardarInventarioCensoForestalDetalleCNCC Exception: "
							+ e.getMessage());
		}
		return result;
	}

	@Override
	public ResultEntity GuardarInventarioPmfiCensoForestalDetalle(MultipartFile file, Integer idPlanManejo,
			Integer idUsuario, InventarioCensoForestalValidarRequest validacionesDto) throws Exception {
		ResultEntity result = new ResultEntity();
		List<InventarioCensoForestalDetalleEntity> listCensoForestal = new ArrayList<>();
		InventarioCensoForestalDetalleEntity inventarioCensoForestalDetalleEntity;

		ResultClassEntity<Integer> responseArchivo = new ResultClassEntity();
		String TipoDocumento = "TDOCINVEN";
		String codigo = "RUTCACONPGMF";
		try {
			responseArchivo = archivoService.registrarArchivoGeneralCod(file, idUsuario, TipoDocumento, codigo);
			log.info("InventarioCensoForestalDetalleServiceImpl - CargarArchivoGeneralCod: "
					+ responseArchivo.getCodigo(), "Proceso realizado correctamente");
		} catch (Exception e) {
			result.setIsSuccess(false);
			result.setMessage("Ocurrió un error. " + e.getMessage());
			log.error("InventarioCensoForestalDetalleServiceImpl - CargarArchivoGeneralCod", e.getMessage());
			return result;
		}

		int filaCelda = 1;
		try {

			File_Util fl = new File_Util();
			int fila = 0;
			int validate = 0;
			if (validacionesDto == null)
				validacionesDto = new InventarioCensoForestalValidarRequest();
			validacionesDto.setResultadoFinal(true);
			String nombreHoja = "Inventario";
			// List<ArrayList<String>> listaExcelCabecera= fl.getExcel(file, nombreHoja,
			// numeroFilaCabecera, 1);
			// CensoForestalDetalleEntity tempotal = new CensoForestalDetalleEntity();
			Integer idUsuarioRegistroWeb = 0;
			// Integer
			// idPlanManejo=Integer.parseInt(tempotal.cadenaRetificadaEnteros(""+listaExcelCabecera.get(0).get(2).trim()));
			// System.out.println("idPlanDeManejo
			// "+tempotal.cadenaRetificadaEnteros(""+listaExcelCabecera.get(0).get(2)));
			// System.out.println("tipoCensoForestal "+ listaExcelCabecera.get(0).get(2));
			// Integer
			// idPlanDeManejo=Integer.parseInt(tempotal.cadenaRetificadaEnteros(""+listaExcelCabecera.get(0).get(2)));
			// String tipoCensoForestal=""+ listaExcelCabecera.get(0).get(2);
			int numeroFila = 2;
			List<ArrayList<String>> listaExcel = fl.getExcelOne(file, nombreHoja, numeroFila, 1);
			java.text.DateFormat fecha = new java.text.SimpleDateFormat("yyyyMMddHHmmss");
			String codigofecha = "" + fecha.format(new java.util.Date());
			String mensaje = "";
			// filaCelda=numeroFila;
			InventarioCensoForestalEntity inventario = new InventarioCensoForestalEntity();
			if (responseArchivo.getSuccess()) {
				inventario.setIdArchivo(responseArchivo.getCodigo());
			} else {
				inventario.setIdArchivo(null);
			}
			inventario.setIdInvenCensoForestal(0);
			inventario.setCodigoGeneral("PMFI");
			inventario.setIdPlanManejo(idPlanManejo);
			inventario.setSubCodigoGeneral("TCENINV");
			inventario.setIdUsuarioRegistro(idUsuario);
			inventario.setCodigoMetodocarga('P');
			ResultEntity responseCenso = new ResultEntity();
			responseCenso = inventarioCensoForestalDetalleRepository.GuardarInvenCensoFore(inventario);
			System.out.println("---::: " + responseCenso.getCodigo());

			for (ArrayList obj : listaExcel) {
				fila++;
				if (obj.get(0) == null || obj.get(0).equals(""))
					break;

				inventarioCensoForestalDetalleEntity = new InventarioCensoForestalDetalleEntity();
				// System.out.println("censoFo gg ");
				inventarioCensoForestalDetalleEntity.setIdInventarioCensoForestal(responseCenso.getCodigo());
				inventarioCensoForestalDetalleEntity.setCorrelativo(("" + obj.get(0)).isEmpty() ? null
						: Integer.parseInt(inventarioCensoForestalDetalleEntity.corrigeEntero("" + obj.get(0))));
				inventarioCensoForestalDetalleEntity
						.setTipoBosque(("" + obj.get(2)).isEmpty() ? null : "" + obj.get(2));
				inventarioCensoForestalDetalleEntity.setParcela(("" + obj.get(3)).isEmpty() ? null
						: "" + inventarioCensoForestalDetalleEntity.corrigeEntero("" + obj.get(3)));
				// : Integer.parseInt(
				// inventarioCensoForestalDetalleEntity.cadenaRetificadaEnteros("" +
				// obj.get(3))));
				inventarioCensoForestalDetalleEntity.setUnidadTrabajo(("" + obj.get(4)).isEmpty() ? null
						: "" + inventarioCensoForestalDetalleEntity.corrigeEntero("" + obj.get(4)));
				// : Integer.parseInt(
				// inventarioCensoForestalDetalleEntity.cadenaRetificadaEnteros("" +
				// obj.get(4))));
				inventarioCensoForestalDetalleEntity
						.setNumeroArbol(("" + obj.get(5)).isEmpty() ? null : "" + obj.get(5));
				// :
				// Double.parseDouble(inventarioCensoForestalDetalleEntity.cadenaRetificadaEnteros(""+obj.get(5))));
				inventarioCensoForestalDetalleEntity.setArbolesHa(null);
				inventarioCensoForestalDetalleEntity
						.setNombreCientifico(("" + obj.get(6)).isEmpty() ? null : "" + obj.get(6));
				inventarioCensoForestalDetalleEntity.setIdNombreCientifico(("" + obj.get(7)).isEmpty() ? null
						: Integer.parseInt(
								inventarioCensoForestalDetalleEntity.cadenaRetificadaEnteros("" + obj.get(7))));
				inventarioCensoForestalDetalleEntity
						.setNombreComun(("" + obj.get(8)).isEmpty() ? null : "" + obj.get(8));
				inventarioCensoForestalDetalleEntity.setIdNombreComun(("" + obj.get(9)).isEmpty() ? null
						: Integer.parseInt(
								inventarioCensoForestalDetalleEntity.cadenaRetificadaEnteros("" + obj.get(9))));
				inventarioCensoForestalDetalleEntity
						.setNombreNativo(("" + obj.get(10)).isEmpty() ? null : "" + obj.get(10));
				inventarioCensoForestalDetalleEntity.setFamilia(("" + obj.get(11)).isEmpty() ? null : "" + obj.get(11));
				inventarioCensoForestalDetalleEntity
						.setDmc(("" + obj.get(13)).isEmpty() ? null : Double.parseDouble("" + obj.get(12)));
				inventarioCensoForestalDetalleEntity
						.setDap(("" + obj.get(13)).isEmpty() ? null : Double.parseDouble("" + obj.get(13)));
				inventarioCensoForestalDetalleEntity
						.setAlturaComercial(("" + obj.get(14)).isEmpty() ? null : Double.parseDouble("" + obj.get(14)));
				inventarioCensoForestalDetalleEntity
						.setAlturaTotal(("" + obj.get(15)).isEmpty() ? null : Double.parseDouble("" + obj.get(15)));
				inventarioCensoForestalDetalleEntity
						.setFactorForma(("" + obj.get(16)).isEmpty() ? null : Double.parseDouble("" + obj.get(16)));
				inventarioCensoForestalDetalleEntity
						.setCodigoCalidadFuste(("" + obj.get(17)).isEmpty() ? null
								: inventarioCensoForestalDetalleEntity.corrigeEntero("" + obj.get(17)));
				inventarioCensoForestalDetalleEntity
						.setCalidadFuste(("" + obj.get(18)).isEmpty() ? null : ("" + obj.get(18)).trim());
				inventarioCensoForestalDetalleEntity.setIdCategoriaVegetacion(("" + obj.get(19)).isEmpty() ? null
						: Integer.parseInt(
								inventarioCensoForestalDetalleEntity.cadenaRetificadaEnteros("" + obj.get(19))));
				inventarioCensoForestalDetalleEntity
						.setCategoriaVegetacion(("" + obj.get(20)).isEmpty() ? null : ("" + obj.get(20)).trim());
				/*
				 * if (inventarioCensoForestalDetalleEntity.getFactorForma() == null) {
				 * validate = 1;
				 * mensaje = "El factor forma es requerido para el cálculo de volumen";
				 * break;
				 * }
				 */
				// Double volumentHa = 0.7854 * inventarioCensoForestalDetalleEntity.getDap() *
				// inventarioCensoForestalDetalleEntity.getAlturaComercial() *
				// inventarioCensoForestalDetalleEntity.getFactorForma();
				// inventarioCensoForestalDetalleEntity.setVolumenHa(volumentHa);
				// Double areaBasal = 0.7854 * inventarioCensoForestalDetalleEntity.getDap();
				// inventarioCensoForestalDetalleEntity.setAreaBasal(areaBasal);
				// inventarioCensoForestalDetalleEntity.setArbolesHa(null);
				// inventarioCensoForestalDetalleEntity.setVolumenHa(null);
				inventarioCensoForestalDetalleEntity.setIdUsuarioRegistro(idUsuario);

				// censoForestalDetalleEntity = censoForestalDetalleEntity.transform(4326);
				// System.out.println("---------------------------------------------------------------------------");
				// System.out.println("censoForestalDetalleEntity
				// "+censoForestalDetalleEntity.toString());
				/*
				 * if (!("" + obj.get(13)).isEmpty() && Double.parseDouble("" + obj.get(13)) >
				 * 200) {
				 * mensaje = mensaje + "El DAP no puede ser mayor a 2 metros, fila: " +
				 * filaCelda;
				 * }
				 * if (!("" + obj.get(14)).isEmpty() && Double.parseDouble("" + obj.get(14)) >
				 * 25) {
				 * mensaje = mensaje +
				 * "La altura comercial no puede ser mayor a 25 metros, fila: " + filaCelda;
				 * }
				 * if (!("" + obj.get(14)).isEmpty() && Double.parseDouble("" + obj.get(14)) >
				 * 35) {
				 * validate = 1;
				 * mensaje = mensaje +
				 * "La altura comercial no puede ser mayor a 35 metros, fila: " + filaCelda;
				 * //break;
				 * }
				 * if (!("" + obj.get(15)).isEmpty() && Double.parseDouble("" + obj.get(15)) >=
				 * 50) {
				 * validate = 1;
				 * mensaje = mensaje + "La altura total no puede ser mayor a 50 metros, fila: "
				 * + filaCelda;
				 * //break;
				 * }
				 */

				/** VALIDACIONES INICIO **/
				if (obj.get(0) != null && !obj.get(0).equals("")) {
					if (inventarioCensoForestalDetalleEntity.getCalidadFuste() != null) {
						if (!validacionesDto.getCalidadFustes()
								.contains(inventarioCensoForestalDetalleEntity.getCalidadFuste())) {
							validacionesDto.getCalidadFustesIncorrectos()
									.add(inventarioCensoForestalDetalleEntity.getCorrelativo().toString());
							validacionesDto.setResultadoFinal(false);
						}
					} else {
						validacionesDto.getCalidadFustesIncorrectos()
								.add(inventarioCensoForestalDetalleEntity.getCorrelativo().toString());
						validacionesDto.setResultadoFinal(false);
					}
					if (inventarioCensoForestalDetalleEntity.getCodigoCalidadFuste() != null) {
						if (!validacionesDto.getIdCalidadFustes()
								.contains(inventarioCensoForestalDetalleEntity.getCodigoCalidadFuste())) {
							validacionesDto.getIdCalidadFustesIncorrectos()
									.add(inventarioCensoForestalDetalleEntity.getCorrelativo().toString());
							validacionesDto.setResultadoFinal(false);
						}
					} else {
						validacionesDto.getIdCalidadFustesIncorrectos()
								.add(inventarioCensoForestalDetalleEntity.getCorrelativo().toString());
						validacionesDto.setResultadoFinal(false);
					}
					if (inventarioCensoForestalDetalleEntity.getCategoriaVegetacion() != null) {
						if (!validacionesDto.getCategoriaVegetacions()
								.contains(inventarioCensoForestalDetalleEntity.getCategoriaVegetacion())) {
							validacionesDto.getCategoriaVegetacionesIncorrectos()
									.add(inventarioCensoForestalDetalleEntity.getCorrelativo().toString());
							validacionesDto.setResultadoFinal(false);
						}
					} else {
						validacionesDto.getCategoriaVegetacionesIncorrectos()
								.add(inventarioCensoForestalDetalleEntity.getCorrelativo().toString());
						validacionesDto.setResultadoFinal(false);
					}
					if (inventarioCensoForestalDetalleEntity.getIdCategoriaVegetacion() != null) {
						if (!validacionesDto.getIdCategoriaVegetacions()
								.contains(inventarioCensoForestalDetalleEntity.getIdCategoriaVegetacion().toString())) {
							validacionesDto.getIdCategoriaVegetacionesIncorrectos()
									.add(inventarioCensoForestalDetalleEntity.getCorrelativo().toString());
							validacionesDto.setResultadoFinal(false);
						}
					} else {
						validacionesDto.getIdCategoriaVegetacionesIncorrectos()
								.add(inventarioCensoForestalDetalleEntity.getCorrelativo().toString());
						validacionesDto.setResultadoFinal(false);
					}

					if (inventarioCensoForestalDetalleEntity.getDap() != null) {
						if (inventarioCensoForestalDetalleEntity.getDap() > 200) {
							System.out.println("MAYO DAP: " + inventarioCensoForestalDetalleEntity.getDap());
							validacionesDto.getDapMayores()
									.add(inventarioCensoForestalDetalleEntity.getCorrelativo().toString());
							validacionesDto.setResultadoFinal(false);
						}
					} else {
						validacionesDto.getNullDap()
								.add(inventarioCensoForestalDetalleEntity.getCorrelativo().toString());
						validacionesDto.setResultadoFinal(false);
					}

					if (inventarioCensoForestalDetalleEntity.getAlturaComercial() != null) {
						if (inventarioCensoForestalDetalleEntity.getAlturaComercial() > 35) {
							validacionesDto.getAlturaComercialmayores()
									.add(inventarioCensoForestalDetalleEntity.getCorrelativo().toString());
							validacionesDto.setAlertResultadoFinal(false);
						}
					} else {
						validacionesDto.getNullAlturacomercial()
								.add(inventarioCensoForestalDetalleEntity.getCorrelativo().toString());
						validacionesDto.setResultadoFinal(false);
					}

					if (inventarioCensoForestalDetalleEntity.getFactorForma() > 0) {

					} else {
						validacionesDto.getNullFactorForma()
								.add(inventarioCensoForestalDetalleEntity.getCorrelativo().toString());
						validacionesDto.setResultadoFinal(false);
					}

					if (inventarioCensoForestalDetalleEntity.getIdNombreCientifico() > 0) {

					} else {
						validacionesDto.getIdCientificosIncorrectos()
								.add(inventarioCensoForestalDetalleEntity.getCorrelativo().toString());
						validacionesDto.setResultadoFinal(false);
					}

					if (inventarioCensoForestalDetalleEntity.getIdNombreComun() >= 0) {

					} else {
						validacionesDto.getIdComunesIncorrectos()
								.add(inventarioCensoForestalDetalleEntity.getCorrelativo().toString());
						validacionesDto.setResultadoFinal(false);
					}

					/*
					 * if (Number(unidadRegistro) > 0 || unidadRegistro == undefined ||
					 * unidadRegistro == null || unidadRegistro == '') {
					 * 
					 * } else {
					 * txUnidadRegistro = txUnidadRegistro + numero + ", ";
					 * resultadoFinal = false;
					 * }
					 */

				}
				/** VALIDACIONES FIN **/

				listCensoForestal.add(inventarioCensoForestalDetalleEntity);
				filaCelda++;
			}

			if (validacionesDto.getResultadoFinal() == true && listCensoForestal.size() > 0) {
				ResultEntity responseListaCenso = new ResultEntity<>();
				// responseListaCenso=RegistrarIndividualCensoForestalDetalle(listCensoForestal);
				responseListaCenso = inventarioCensoForestalDetalleRepository
						.GuardarInventarioCensoForestalDetalleType(listCensoForestal, idPlanManejo);
				// if(responseListaCenso.getData()!=null && responseListaCenso.getSuccess() &&
				// responseListaCenso.getData().toString().contains("Se registró la linea con
				// exito.")){
				System.out.println("SERVICE : " + responseListaCenso.getIsSuccess());
				if (responseListaCenso.getIsSuccess()) {
					// result.setData(listCensoForestal);
					if (mensaje.equals("")) {
						mensaje = "El inventario se registró correctamente.";
					} else {
						mensaje = "El inventario se registró correctamente, con las siguientes alertas; " + mensaje;
					}
					result.setIsSuccess(true);
					result.setItem(validacionesDto);
					result.setMessage(mensaje);
					inventarioCensoForestalDetalleRepository.inventarioCensoCalcular(idPlanManejo,
							responseCenso.getCodigo());
				} else {
					result.setIsSuccess(false);
					result.setItem(validacionesDto);
					result.setMessage(
							"No se registro el Inventario, revise los datos ingresados, elimine el archivo y cargue nuevamente.");
				}
			} else {
				result.setIsSuccess(false);
				result.setItem(validacionesDto);
				result.setMessage(
						"Se alertaron datos que requieren ser subsanados, revise los datos ingresados, elimine el archivo y cargue nuevamente.");
				return result;
			}

		} catch (QueryTimeoutException e) {
			// Handle the timeout exception
			result.setIsSuccess(false);
			result.setMessage("Ocurrió un error. " + e.getMessage());
			log.error(
					"InventarioCensoForestalDetalleServiceImpl - GuardarInventarioCensoForestalDetalle QueryTimeoutException:"
							+ e.getMessage());
		} catch (Exception e) {
			result.setIsSuccess(false);
			result.setMessage("Ocurrió un error. " + e.getMessage());
			log.error("InventarioCensoForestalDetalleServiceImpl - GuardarInventarioCensoForestalDetalle Exception: "
					+ e.getMessage());
		} /*
			 * catch (QueryTimeoutException e) { //Handle the timeout exception }
			 */
		return result;
	}

	@Override
	public ResultEntity GuardarInventarioCensoForestalDetallePO(MultipartFile file, EspacialRequest item)
			throws Exception {
		ResultEntity result = new ResultEntity();
		List<InventarioCensoForestalDetalleEntity> listCensoForestal = new ArrayList<>();
		InventarioCensoForestalDetalleEntity inventarioCensoForestalDetalleEntity;

		ResultClassEntity<Integer> responseArchivo = new ResultClassEntity();
		String TipoDocumento = "TDOCCENSO";
		String codigo = "RUTCACONPGMF";
		try {
			responseArchivo = archivoService.registrarArchivoGeneralCod(file, item.getIdUsuario(), TipoDocumento,
					codigo);
			log.info("InventarioCensoForestalDetalleServiceImpl - CargarArchivoGeneralCod: "
					+ responseArchivo.getCodigo(), "Proceso realizado correctamente");
		} catch (Exception e) {
			log.error("InventarioCensoForestalDetalleServiceImpl - CargarArchivoGeneralCod", e.getMessage());
		}

		int filaCelda = 1;
		try {

			File_Util fl = new File_Util();
			int fila = 0;
			boolean validate = false;
			String nombreHoja = "Censo";
			// List<ArrayList<String>> listaExcelCabecera= fl.getExcel(file, nombreHoja,
			// numeroFilaCabecera, 1);
			// CensoForestalDetalleEntity tempotal = new CensoForestalDetalleEntity();
			Integer idUsuarioRegistroWeb = 0;
			// Integer
			// idPlanManejo=Integer.parseInt(tempotal.cadenaRetificadaEnteros(""+listaExcelCabecera.get(0).get(2).trim()));
			// System.out.println("idPlanDeManejo
			// "+tempotal.cadenaRetificadaEnteros(""+listaExcelCabecera.get(0).get(2)));
			// System.out.println("tipoCensoForestal "+ listaExcelCabecera.get(0).get(2));
			// Integer
			// idPlanDeManejo=Integer.parseInt(tempotal.cadenaRetificadaEnteros(""+listaExcelCabecera.get(0).get(2)));
			// String tipoCensoForestal=""+ listaExcelCabecera.get(0).get(2);
			int numeroFila = 2;
			List<ArrayList<String>> listaExcel = fl.getExcelOne(file, nombreHoja, numeroFila, 1);
			java.text.DateFormat fecha = new java.text.SimpleDateFormat("yyyyMMddHHmmss");
			String codigofecha = "" + fecha.format(new java.util.Date());
			String mensaje = "";
			// filaCelda=numeroFila;
			InventarioCensoForestalEntity censo = new InventarioCensoForestalEntity();
			if (responseArchivo.getSuccess()) {
				censo.setIdArchivo(responseArchivo.getCodigo());
			} else {
				censo.setIdArchivo(null);
			}
			censo.setIdInvenCensoForestal(0);
			censo.setCodigoGeneral("PO");
			censo.setIdPlanManejo(item.getIdPlanManejo());
			censo.setSubCodigoGeneral("TCENCEN");// TCENINV
			censo.setIdUsuarioRegistro(item.getIdUsuario());
			censo.setCodigoMetodocarga('P');
			ResultEntity responseCenso = new ResultEntity();
			responseCenso = inventarioCensoForestalDetalleRepository.GuardarInvenCensoFore(censo);
			// System.out.println("---::: "+responseCenso.getCodigo());
			List<Geometry> geometrias = new ArrayList<>();
			GeometryFactory gf = new GeometryFactory();
			int sridBd = InventarioCensoForestalDetalleServiceImpl.SRIDBD;
			for (ArrayList obj : listaExcel) {
				fila++;
				if (obj.get(0) == null || obj.get(0).equals(""))
					break;
				// System.out.println("obj.get(2) : "+obj.get(2));
				if (obj.get(2) == null || obj.get(2).equals(""))
					break;

				inventarioCensoForestalDetalleEntity = new InventarioCensoForestalDetalleEntity();
				// log.info("GuardarInventarioCensoForestalDetallePO - censoForestal fila:
				// "+fila);
				// System.out.println("obj.get(28): "+obj.get(28));
				inventarioCensoForestalDetalleEntity.setIdInventarioCensoForestal(responseCenso.getCodigo());
				inventarioCensoForestalDetalleEntity.setIdParcela(("" + obj.get(2)).isEmpty() ? null
						: Integer.parseInt(
								inventarioCensoForestalDetalleEntity.cadenaRetificadaEnteros("" + obj.get(2))));
				inventarioCensoForestalDetalleEntity
						.setUnidadTrabajo(("" + obj.get(3)).isEmpty() ? null : "" + obj.get(3));
				// : Integer.parseInt(
				// inventarioCensoForestalDetalleEntity.cadenaRetificadaEnteros("" +
				// obj.get(3))));
				inventarioCensoForestalDetalleEntity.setFaja(("" + obj.get(4)).isEmpty() ? null : "" + obj.get(4));
				// : Integer.parseInt(inventarioCensoForestalDetalleEntity
				// .cadenaRetificadaEnteros("" + obj.get(4))));/** add **/
				// inventarioCensoForestalDetalleEntity.setArbolesHa((""+obj.get(5)).isEmpty() ?
				// null :
				// Double.parseDouble(inventarioCensoForestalDetalleEntity.cadenaRetificadaEnteros(""+obj.get(5))));
				inventarioCensoForestalDetalleEntity.setArbolesHa(null);
				inventarioCensoForestalDetalleEntity
						.setCodigoArbol(("" + obj.get(6)).isEmpty() ? null : "" + obj.get(6));/** add **/
				inventarioCensoForestalDetalleEntity
						.setCodigoArbolMc(("" + obj.get(7)).isEmpty() ? null : "" + obj.get(7));/** add **/
				inventarioCensoForestalDetalleEntity
						.setNombreCientifico(("" + obj.get(8)).isEmpty() ? null : "" + obj.get(8));
				inventarioCensoForestalDetalleEntity.setIdNombreCientifico(("" + obj.get(9)).isEmpty() ? null
						: Integer.parseInt(
								inventarioCensoForestalDetalleEntity.cadenaRetificadaEnteros("" + obj.get(9))));
				inventarioCensoForestalDetalleEntity
						.setNombreComun(("" + obj.get(10)).isEmpty() ? null : "" + obj.get(10));
				inventarioCensoForestalDetalleEntity.setIdNombreComun(("" + obj.get(11)).isEmpty() ? null
						: Integer.parseInt(
								inventarioCensoForestalDetalleEntity.cadenaRetificadaEnteros("" + obj.get(11))));
				inventarioCensoForestalDetalleEntity
						.setNombreNativo(("" + obj.get(12)).isEmpty() ? null : "" + obj.get(12));
				inventarioCensoForestalDetalleEntity.setFamilia(("" + obj.get(13)).isEmpty() ? null : "" + obj.get(13));
				inventarioCensoForestalDetalleEntity
						.setDmc(("" + obj.get(14)).isEmpty() ? null : Double.parseDouble("" + obj.get(14)));
				inventarioCensoForestalDetalleEntity
						.setNombreComercial(("" + obj.get(15)).isEmpty() ? null : "" + obj.get(15));
				inventarioCensoForestalDetalleEntity
						.setDap(("" + obj.get(16)).isEmpty() ? null : Double.parseDouble("" + obj.get(16)));// Double.parseDouble(""+obj.get(18))
				inventarioCensoForestalDetalleEntity
						.setAlturaComercial(("" + obj.get(17)).isEmpty() ? null : Double.parseDouble("" + obj.get(17)));
				inventarioCensoForestalDetalleEntity
						.setFactorForma(("" + obj.get(18)).isEmpty() ? null : Double.parseDouble("" + obj.get(18)));
				inventarioCensoForestalDetalleEntity
						.setVolumen(("" + obj.get(19)).isEmpty() ? null : Double.parseDouble("" + obj.get(19)));
				inventarioCensoForestalDetalleEntity.setIdCalidadFuste(("" + obj.get(20)).isEmpty() ? null
						: Integer.parseInt(
								inventarioCensoForestalDetalleEntity.cadenaRetificadaEnteros("" + obj.get(20))));
				inventarioCensoForestalDetalleEntity
						.setCodigoCalidadFuste(("" + obj.get(21)).isEmpty() ? null : "" + obj.get(21));
				inventarioCensoForestalDetalleEntity
						.setCodigoEstadoFitoSanitario(("" + obj.get(22)).isEmpty() ? null : "" + obj.get(22));
				inventarioCensoForestalDetalleEntity
						.setEstadoFitoSanitario(("" + obj.get(23)).isEmpty() ? null : "" + obj.get(23));
				inventarioCensoForestalDetalleEntity.setIdCondicionArbol(("" + obj.get(24)).isEmpty() ? null
						: Integer.parseInt(
								inventarioCensoForestalDetalleEntity.cadenaRetificadaEnteros("" + obj.get(24))));
				inventarioCensoForestalDetalleEntity
						.setCondicionArbol(("" + obj.get(25)).isEmpty() ? null : "" + obj.get(25));
				inventarioCensoForestalDetalleEntity.setCoordenadaEste(
						("" + obj.get(26)).isEmpty() ? null : BigDecimal.valueOf(Double.parseDouble("" + obj.get(26))));
				inventarioCensoForestalDetalleEntity.setCoordenaddNorte(
						("" + obj.get(27)).isEmpty() ? null : BigDecimal.valueOf(Double.parseDouble("" + obj.get(27))));
				Double zona = Double.parseDouble("" + obj.get(28));
				inventarioCensoForestalDetalleEntity
						.setZona(("" + obj.get(28)).isEmpty() ? null : "" + zona.intValue());
				if (obj.size() == 30) {
					inventarioCensoForestalDetalleEntity
							.setDescripcion(("" + obj.get(29)).isEmpty() ? null : "" + obj.get(29));
				} else {
					inventarioCensoForestalDetalleEntity.setDescripcion(null);
				}

				/*
				 * if (inventarioCensoForestalDetalleEntity.getFactorForma() == null) { validate
				 * = 1; mensaje = "El factor forma es requerido para el cálculo de volumen";
				 * break; }
				 */
				// Double volumentHa = 0.7854 * inventarioCensoForestalDetalleEntity.getDap() *
				// inventarioCensoForestalDetalleEntity.getAlturaComercial() *
				// inventarioCensoForestalDetalleEntity.getFactorForma();
				inventarioCensoForestalDetalleEntity.setVolumenHa(null);
				// Double areaBasal = 0.7854 * inventarioCensoForestalDetalleEntity.getDap();
				inventarioCensoForestalDetalleEntity.setAreaBasal(null);
				inventarioCensoForestalDetalleEntity.setArbolesHa(null);
				inventarioCensoForestalDetalleEntity.setVolumenHa(null);
				inventarioCensoForestalDetalleEntity.setIdUsuarioRegistro(item.getIdUsuario());

				// censoForestalDetalleEntity = censoForestalDetalleEntity.transform(4326);
				// System.out.println("---------------------------------------------------------------------------");
				// System.out.println("censoForestalDetalleEntity
				// "+censoForestalDetalleEntity.toString());
				/*
				 * if (!("" + obj.get(16)).isEmpty() && Double.parseDouble("" + obj.get(16)) >
				 * 200) {
				 * mensaje = mensaje + "El DAP no puede ser mayor a 2 metros, fila: " +
				 * filaCelda;
				 * }
				 * if (!("" + obj.get(17)).isEmpty() && Double.parseDouble("" + obj.get(17)) >
				 * 25) {
				 * mensaje = mensaje +
				 * "La altura comercial no puede ser mayor a 25 metros, fila: " + filaCelda;
				 * }
				 * if (!("" + obj.get(17)).isEmpty() && Double.parseDouble("" + obj.get(17)) >
				 * 35) {
				 * validate = true;
				 * mensaje = mensaje +
				 * "La altura comercial no puede ser mayor a 35 metros, fila: " + filaCelda;
				 * break;
				 * }
				 */
				/*
				 * if (!(""+obj.get(15)).isEmpty() && Double.parseDouble(""+obj.get(15)) >= 50 )
				 * { validate = 1; mensaje = mensaje +
				 * "La altura total no puede ser mayor a 50 metros, fila: " + filaCelda; break;
				 * }
				 */
				listCensoForestal.add(inventarioCensoForestalDetalleEntity);
				double x = inventarioCensoForestalDetalleEntity.getCoordenadaEste().doubleValue();
				double y = inventarioCensoForestalDetalleEntity.getCoordenaddNorte().doubleValue();
				Integer srid = inventarioCensoForestalDetalleEntity.getSrid();
				Point punto = gf.createPoint(new CoordinateXY(x, y));
				punto.setSRID(srid);
				Geometry geometria = Projector.execute(punto, sridBd);
				geometrias.add(geometria);
				filaCelda++;
			}
			if (validate == false && listCensoForestal.size() > 0) {

				ResultEntity responseListaCenso = inventarioCensoForestalDetalleRepository
						.GuardarInventarioCensoForestalDetallePOType(listCensoForestal, item.getIdPlanManejo());
				// if(responseListaCenso.getData()!=null && responseListaCenso.getSuccess() &&
				// responseListaCenso.getData().toString().contains("Se registró la linea con
				// exito.")){
				if (responseListaCenso.getIsSuccess()) {
					// result.setData(listCensoForestal);
					if (mensaje.equals("")) {
						mensaje = "El censo se registró correctamente.";
					} else {
						mensaje = "El censo se registró correctamente, con las siguientes alertas; " + mensaje;
					}
					result.setIsSuccess(true);
					result.setMessage(mensaje);
					MultiPoint multiPunto = gf
							.createMultiPoint(geometrias.stream().collect(Collectors.toList())
									.toArray(new Point[geometrias.size()]));
					multiPunto.setSRID(geometrias.get(0).getSRID());

					PropertyMap propiedades = new PropertyMap();
					propiedades.put("srid", sridBd);
					propiedades.put("sridOriginal", sridBd);
					propiedades.put("area", 0);
					GeometriaEntity itemGeometria = new GeometriaEntity();
					itemGeometria.setGeometria(multiPunto);
					itemGeometria.setPropiedades(propiedades);
					itemGeometria.setSridOriginal(sridBd);
					itemGeometria.setColor(item.getColor());
					itemGeometria.setNombre(item.getNombre());
					itemGeometria.setIdUsuario(item.getIdUsuario());
					PlanManejoGeometriaEntity itemPlanManejo = new PlanManejoGeometriaEntity();
					itemPlanManejo.getDocumentos().add(new DocumentoDetalleEntity());
					itemPlanManejo.getDocumentos().get(0).setIdArchivo(responseArchivo.getCodigo());
					itemPlanManejo.setIdPlanManejo(item.getIdPlanManejo());
					itemPlanManejo.setTipoGeometria(item.getTipoGeometria());

					this.repositorioPlanManejo.registrarGeometria(dataSource, itemPlanManejo, itemGeometria);
				} else {
					result.setIsSuccess(false);
					result.setMessage("No se registro." + responseListaCenso.getMessage());
				}
			} else {
				result.setIsSuccess(false);
				result.setMessage("" + mensaje);
			}
		} catch (Exception e) {
			result.setIsSuccess(false);
			result.setMessage("Ocurrió un error. " + e.getMessage() + "\nFila :" + filaCelda);
			log.error("ERROR CENSO");
			log.error(e);
		}
		return result;
	}

	@Override
	public ResultEntity guardarInventarioCensoForestalDetallePMFI(MultipartFile file, Integer idPlanManejo,
			Integer idUsuario) throws Exception {
		ResultEntity result = new ResultEntity();
		List<InventarioCensoForestalDetalleEntity> listCensoForestal = new ArrayList<>();
		InventarioCensoForestalDetalleEntity inventarioCensoForestalDetalleEntity;

		ResultClassEntity<Integer> responseArchivo = new ResultClassEntity();
		String TipoDocumento = "TDOCCENSO";
		String codigo = "RUTCACONPGMF";
		try {
			responseArchivo = archivoService.registrarArchivoGeneralCod(file, idUsuario, TipoDocumento, codigo);
			log.info("InventarioCensoForestalDetalleServiceImpl - CargarArchivoGeneralCod: "
					+ responseArchivo.getCodigo(), "Proceso realizado correctamente");
		} catch (Exception e) {
			log.error("InventarioCensoForestalDetalleServiceImpl - CargarArchivoGeneralCod", e.getMessage());
		}

		int filaCelda = 1;
		try {

			File_Util fl = new File_Util();
			int fila = 0;
			int validate = 0;
			String nombreHoja = "Censo";
			// List<ArrayList<String>> listaExcelCabecera= fl.getExcel(file, nombreHoja,
			// numeroFilaCabecera, 1);
			// CensoForestalDetalleEntity tempotal = new CensoForestalDetalleEntity();
			Integer idUsuarioRegistroWeb = 0;
			// Integer
			// idPlanManejo=Integer.parseInt(tempotal.cadenaRetificadaEnteros(""+listaExcelCabecera.get(0).get(2).trim()));
			// System.out.println("idPlanDeManejo
			// "+tempotal.cadenaRetificadaEnteros(""+listaExcelCabecera.get(0).get(2)));
			// System.out.println("tipoCensoForestal "+ listaExcelCabecera.get(0).get(2));
			// Integer
			// idPlanDeManejo=Integer.parseInt(tempotal.cadenaRetificadaEnteros(""+listaExcelCabecera.get(0).get(2)));
			// String tipoCensoForestal=""+ listaExcelCabecera.get(0).get(2);
			int numeroFila = 2;
			List<ArrayList<String>> listaExcel = fl.getExcelOne(file, nombreHoja, numeroFila, 1);
			java.text.DateFormat fecha = new java.text.SimpleDateFormat("yyyyMMddHHmmss");
			String codigofecha = "" + fecha.format(new java.util.Date());
			String mensaje = "";
			// filaCelda=numeroFila;
			InventarioCensoForestalEntity censo = new InventarioCensoForestalEntity();
			if (responseArchivo.getSuccess()) {
				censo.setIdArchivo(responseArchivo.getCodigo());
			} else {
				censo.setIdArchivo(null);
			}
			censo.setIdInvenCensoForestal(0);
			censo.setCodigoGeneral("PMFI");
			censo.setIdPlanManejo(idPlanManejo);
			censo.setSubCodigoGeneral("TCENCEN");// TCENINV
			censo.setIdUsuarioRegistro(idUsuario);
			censo.setCodigoMetodocarga('P');
			ResultEntity responseCenso = new ResultEntity();
			responseCenso = inventarioCensoForestalDetalleRepository.GuardarInvenCensoFore(censo);
			// System.out.println("---::: "+responseCenso.getCodigo());

			for (ArrayList obj : listaExcel) {
				fila++;
				if (obj.get(0) == null || obj.get(0).equals(""))
					break;
				// System.out.println("obj.get(2) : "+obj.get(2));
				if (obj.get(2) == null || obj.get(2).equals(""))
					break;

				inventarioCensoForestalDetalleEntity = new InventarioCensoForestalDetalleEntity();
				// log.info("GuardarInventarioCensoForestalDetallePO - censoForestal fila:
				// "+fila);
				// System.out.println("obj.get(28): "+obj.get(28));
				inventarioCensoForestalDetalleEntity.setIdInventarioCensoForestal(responseCenso.getCodigo());
				inventarioCensoForestalDetalleEntity.setIdParcela(("" + obj.get(2)).isEmpty() ? null
						: Integer.parseInt(
								inventarioCensoForestalDetalleEntity.cadenaRetificadaEnteros("" + obj.get(2))));
				inventarioCensoForestalDetalleEntity
						.setUnidadTrabajo(("" + obj.get(3)).isEmpty() ? null : "" + obj.get(3));
				// : Integer.parseInt(
				// inventarioCensoForestalDetalleEntity.cadenaRetificadaEnteros("" +
				// obj.get(3))));
				inventarioCensoForestalDetalleEntity.setFaja(("" + obj.get(4)).isEmpty() ? null : "" + obj.get(4));
				// : Integer.parseInt(inventarioCensoForestalDetalleEntity
				// .cadenaRetificadaEnteros("" + obj.get(4))));/** add **/
				// inventarioCensoForestalDetalleEntity.setArbolesHa((""+obj.get(5)).isEmpty() ?
				// null :
				// Double.parseDouble(inventarioCensoForestalDetalleEntity.cadenaRetificadaEnteros(""+obj.get(5))));
				inventarioCensoForestalDetalleEntity.setArbolesHa(null);
				inventarioCensoForestalDetalleEntity
						.setCodigoArbol(("" + obj.get(6)).isEmpty() ? null : "" + obj.get(6));/** add **/
				inventarioCensoForestalDetalleEntity
						.setCodigoArbolMc(("" + obj.get(7)).isEmpty() ? null : "" + obj.get(7));/** add **/
				inventarioCensoForestalDetalleEntity
						.setNombreCientifico(("" + obj.get(8)).isEmpty() ? null : "" + obj.get(8));
				inventarioCensoForestalDetalleEntity.setIdNombreCientifico(("" + obj.get(9)).isEmpty() ? null
						: Integer.parseInt(
								inventarioCensoForestalDetalleEntity.cadenaRetificadaEnteros("" + obj.get(9))));
				inventarioCensoForestalDetalleEntity
						.setNombreComun(("" + obj.get(10)).isEmpty() ? null : "" + obj.get(10));
				inventarioCensoForestalDetalleEntity.setIdNombreComun(("" + obj.get(11)).isEmpty() ? null
						: Integer.parseInt(
								inventarioCensoForestalDetalleEntity.cadenaRetificadaEnteros("" + obj.get(11))));
				inventarioCensoForestalDetalleEntity
						.setNombreNativo(("" + obj.get(12)).isEmpty() ? null : "" + obj.get(12));
				inventarioCensoForestalDetalleEntity.setFamilia(("" + obj.get(13)).isEmpty() ? null : "" + obj.get(13));
				inventarioCensoForestalDetalleEntity
						.setDmc(("" + obj.get(14)).isEmpty() ? null : Double.parseDouble("" + obj.get(14)));
				inventarioCensoForestalDetalleEntity
						.setNombreComercial(("" + obj.get(15)).isEmpty() ? null : "" + obj.get(15));
				inventarioCensoForestalDetalleEntity
						.setDap(("" + obj.get(16)).isEmpty() ? null : Double.parseDouble("" + obj.get(16)));// Double.parseDouble(""+obj.get(18))
				inventarioCensoForestalDetalleEntity
						.setAlturaComercial(("" + obj.get(17)).isEmpty() ? null : Double.parseDouble("" + obj.get(17)));
				inventarioCensoForestalDetalleEntity
						.setFactorForma(("" + obj.get(18)).isEmpty() ? null : Double.parseDouble("" + obj.get(18)));
				inventarioCensoForestalDetalleEntity
						.setVolumen(("" + obj.get(19)).isEmpty() ? null : Double.parseDouble("" + obj.get(19)));
				inventarioCensoForestalDetalleEntity.setIdCalidadFuste(("" + obj.get(20)).isEmpty() ? null
						: Integer.parseInt(
								inventarioCensoForestalDetalleEntity.cadenaRetificadaEnteros("" + obj.get(20))));
				inventarioCensoForestalDetalleEntity
						.setCodigoCalidadFuste(("" + obj.get(21)).isEmpty() ? null : "" + obj.get(21));
				inventarioCensoForestalDetalleEntity
						.setCodigoEstadoFitoSanitario(("" + obj.get(22)).isEmpty() ? null : "" + obj.get(22));
				inventarioCensoForestalDetalleEntity
						.setEstadoFitoSanitario(("" + obj.get(23)).isEmpty() ? null : "" + obj.get(23));
				inventarioCensoForestalDetalleEntity.setIdCondicionArbol(("" + obj.get(24)).isEmpty() ? null
						: Integer.parseInt(
								inventarioCensoForestalDetalleEntity.cadenaRetificadaEnteros("" + obj.get(24))));
				inventarioCensoForestalDetalleEntity
						.setCondicionArbol(("" + obj.get(25)).isEmpty() ? null : "" + obj.get(25));
				inventarioCensoForestalDetalleEntity.setCoordenadaEste(
						("" + obj.get(26)).isEmpty() ? null : BigDecimal.valueOf(Double.parseDouble("" + obj.get(26))));
				inventarioCensoForestalDetalleEntity.setCoordenaddNorte(
						("" + obj.get(27)).isEmpty() ? null : BigDecimal.valueOf(Double.parseDouble("" + obj.get(27))));
				Double zona = Double.parseDouble("" + obj.get(28));
				inventarioCensoForestalDetalleEntity
						.setZona(("" + obj.get(28)).isEmpty() ? null : "" + zona.intValue());
				if (obj.size() == 30) {
					inventarioCensoForestalDetalleEntity
							.setDescripcion(("" + obj.get(29)).isEmpty() ? null : "" + obj.get(29));
				} else {
					inventarioCensoForestalDetalleEntity.setDescripcion(null);
				}

				/*
				 * if (inventarioCensoForestalDetalleEntity.getFactorForma() == null) { validate
				 * = 1; mensaje = "El factor forma es requerido para el cálculo de volumen";
				 * break; }
				 */
				// Double volumentHa = 0.7854 * inventarioCensoForestalDetalleEntity.getDap() *
				// inventarioCensoForestalDetalleEntity.getAlturaComercial() *
				// inventarioCensoForestalDetalleEntity.getFactorForma();
				inventarioCensoForestalDetalleEntity.setVolumenHa(null);
				// Double areaBasal = 0.7854 * inventarioCensoForestalDetalleEntity.getDap();
				inventarioCensoForestalDetalleEntity.setAreaBasal(null);
				inventarioCensoForestalDetalleEntity.setArbolesHa(null);
				inventarioCensoForestalDetalleEntity.setVolumenHa(null);
				inventarioCensoForestalDetalleEntity.setIdUsuarioRegistro(idUsuario);

				// censoForestalDetalleEntity = censoForestalDetalleEntity.transform(4326);
				// System.out.println("---------------------------------------------------------------------------");
				// System.out.println("censoForestalDetalleEntity
				// "+censoForestalDetalleEntity.toString());
				/*
				 * if (!("" + obj.get(16)).isEmpty() && Double.parseDouble("" + obj.get(16)) >
				 * 200) {
				 * mensaje = mensaje + "El DAP no puede ser mayor a 2 metros, fila: " +
				 * filaCelda;
				 * }
				 * if (!("" + obj.get(17)).isEmpty() && Double.parseDouble("" + obj.get(17)) >
				 * 25) {
				 * mensaje = mensaje +
				 * "La altura comercial no puede ser mayor a 25 metros, fila: " + filaCelda;
				 * }
				 * if (!("" + obj.get(17)).isEmpty() && Double.parseDouble("" + obj.get(17)) >
				 * 35) {
				 * validate = 1;
				 * mensaje = mensaje +
				 * "La altura comercial no puede ser mayor a 35 metros, fila: " + filaCelda;
				 * break;
				 * }
				 */
				/*
				 * if (!(""+obj.get(15)).isEmpty() && Double.parseDouble(""+obj.get(15)) >= 50 )
				 * { validate = 1; mensaje = mensaje +
				 * "La altura total no puede ser mayor a 50 metros, fila: " + filaCelda; break;
				 * }
				 */
				listCensoForestal.add(inventarioCensoForestalDetalleEntity);
				filaCelda++;
			}
			if (validate == 0 && listCensoForestal.size() > 0) {
				ResultEntity responseListaCenso = new ResultEntity<>();
				// responseListaCenso=RegistrarIndividualCensoForestalDetalle(listCensoForestal);
				responseListaCenso = inventarioCensoForestalDetalleRepository
						.GuardarInventarioCensoForestalDetallePOType(listCensoForestal, idPlanManejo);

				// if(responseListaCenso.getData()!=null && responseListaCenso.getSuccess() &&
				// responseListaCenso.getData().toString().contains("Se registró la linea con
				// exito.")){
				if (responseListaCenso.getIsSuccess()) {
					// result.setData(listCensoForestal);
					if (mensaje.equals("")) {
						mensaje = "El censo se registró correctamente.";
					} else {
						mensaje = "El censo se registró correctamente, con las siguientes alertas; " + mensaje;
					}
					result.setIsSuccess(true);
					result.setMessage(mensaje);
					inventarioCensoForestalDetalleRepository.registrarGeometriaEspecie(idPlanManejo);
				} else {
					result.setIsSuccess(false);
					result.setMessage("No se registro." + responseListaCenso.getMessage());
				}
			} else {
				result.setIsSuccess(false);
				result.setMessage("" + mensaje);
			}
		} catch (Exception e) {
			result.setIsSuccess(false);
			result.setMessage("Ocurrió un error. " + e.getMessage() + "\nFila :" + filaCelda);
			log.error("ERROR CENSO");
			log.error(e);
		}
		return result;
	}

	public ResultClassEntity<Map<Integer, String>> RegistrarIndividualCensoForestalDetalle(
			List<InventarioCensoForestalDetalleEntity> obj) throws Exception {

		ResultClassEntity<Map<Integer, String>> result = new ResultClassEntity<>();
		Map<Integer, String> dictionary = new HashMap();

		Integer index = 1;
		for (InventarioCensoForestalDetalleEntity inventarioCensoForestalDetalleEntity : obj) {

			try {
				// System.out.println("INV DET:
				// "+inventarioCensoForestalDetalleEntity.toString());
				inventarioCensoForestalDetalleRepository
						.GuardarInventarioCensoForestalDetalle(inventarioCensoForestalDetalleEntity);

				dictionary.put(index, "Se registró la linea con exito.");
			} catch (Exception e) {
				dictionary.put(index, "Ocurrió un error | " + e.getMessage());
			} finally {
				index++;
			}
		}
		result.setData(dictionary);
		result.setSuccess(true);
		return result;
	}
	//EPB: Utilizado por PGMFA
	@Override
	public ResultEntity resultadosPotencialMaderable(Integer idPlanManejo, String typeModule) throws Exception {
		ResultEntity result = new ResultEntity();
		ResumenPotencialMaderableDTO resumenPotencialMaderable = new ResumenPotencialMaderableDTO();
		List<PotencialMaderableValoresPromedioDTO> potencialMaderableValoresPromedioList = new ArrayList<>();
		potencialMaderableValoresPromedioList = inventarioCensoForestalDetalleRepository
				.potencialMaderableValoresPromedio(idPlanManejo);
		BigDecimal totalArbolesHa = BigDecimal.valueOf(0);
		BigDecimal totalAreabasalHa = BigDecimal.valueOf(0);
		BigDecimal totalVolumenHa = BigDecimal.valueOf(0);

		BigDecimal totalArbolesTipobosque = BigDecimal.valueOf(0);
		BigDecimal totalAreabasalTipobosque = BigDecimal.valueOf(0);
		BigDecimal totalVolumenTipobosque = BigDecimal.valueOf(0);

		// INVOCAMOS A PLAN MANEJO GEOMETRIA PARA OBTENER EL AREA PRODUCCION FORESTAL
		ResultClassEntity resultado = new ResultClassEntity();// listarTipoBosquePorBQyCatOrden
		PlanManejoGeometriaTipoBosqueDto dto = new PlanManejoGeometriaTipoBosqueDto();

		dto.setIdPlanManejo(idPlanManejo);
		dto.setCodigoTipoGeometria("TPPARC");
		dto.setCodigoSeccion(typeModule);

		resultado = planManejoGeometriaServiceImpl.listarTipoBosquePorBQyCatOrden(dto);
		List<PlanManejoGeometriaDivisionAdmResponse> listaDivisionAdminintrativa = new ArrayList<>();
		listaDivisionAdminintrativa = (List<PlanManejoGeometriaDivisionAdmResponse>) resultado.getData();
		System.out.println("listaDivisionAdminintrativa.size(): " + listaDivisionAdminintrativa.size());

		for (PotencialMaderableValoresPromedioDTO vpArea : potencialMaderableValoresPromedioList) {// los tipos de bosque con sus áreas
			BigDecimal totalAreaTp = BigDecimal.ZERO;
			for (PlanManejoGeometriaDivisionAdmResponse divisionAdministrativa : listaDivisionAdminintrativa) {
				for (TipoBosqueEntity tipoBosque : divisionAdministrativa.getTipoBosque()) {
					if (tipoBosque.getDescripcion().equals(vpArea.getNombreTipoBosque())) {
						totalAreaTp = totalAreaTp.add(new BigDecimal(tipoBosque.getArea()));
					}
				}
			}
			vpArea.setArea((totalAreaTp.divide(BigDecimal.valueOf(10000.0))).setScale(4, BigDecimal.ROUND_HALF_UP));
		}

		for (PotencialMaderableValoresPromedioDTO vp : potencialMaderableValoresPromedioList) {
			List<PotencialMaderableValoresPromedioDetalleDTO> potencialMaderableValoresPromedioDetalleList = new ArrayList<>(); 
			if (vp.getArea().intValue() > 0) {
				potencialMaderableValoresPromedioDetalleList = inventarioCensoForestalDetalleRepository
				.potencialMaderableValoresPromedioDetalle(idPlanManejo, vp.getIdTipoBosque(), vp.getArea());
				for (PotencialMaderableValoresPromedioDetalleDTO vpd : potencialMaderableValoresPromedioDetalleList) {
					totalArbolesHa = totalArbolesHa.add(vpd.getArbolesHa());
					totalAreabasalHa = totalAreabasalHa.add(vpd.getAreabasalHa());
					totalVolumenHa = totalVolumenHa.add(vpd.getVolumenHa());

					totalArbolesTipobosque = totalArbolesTipobosque.add(vpd.getArbolesTipobosque());
					totalAreabasalTipobosque = totalAreabasalTipobosque.add(vpd.getAreabasalTipobosque());
					totalVolumenTipobosque = totalVolumenTipobosque.add(vpd.getVolumenTipobosque());
				}
				vp.setPotencialMaderableValoresPromedioDetalleList(potencialMaderableValoresPromedioDetalleList);
			}
		}
		resumenPotencialMaderable.setTotalArbolesHa(totalArbolesHa);
		resumenPotencialMaderable.setTotalAreabasalHa(totalAreabasalHa);
		resumenPotencialMaderable.setTotalVolumenHa(totalVolumenHa);
		resumenPotencialMaderable.setTotalArbolesTipobosque(totalArbolesTipobosque);
		resumenPotencialMaderable.setTotalAreabasalTipobosque(totalAreabasalTipobosque);
		resumenPotencialMaderable.setTotalVolumenTipobosque(totalVolumenTipobosque);
		resumenPotencialMaderable.setPotencialMaderableValoresPromedioList(potencialMaderableValoresPromedioList);
		// recursosforestales.setRecursosForestalesMaderablesParcelas(recursosforestalesParcelas);
		result.setItem(resumenPotencialMaderable);
		result.setIsSuccess(true);
		result.setMessage("Se lista la información correctamente.");
		return result;
	}

	@Override
	public ResultEntity resultadosFustalMaderable(Integer idPlanManejo, String typeModule) throws Exception {
		ResultEntity result = new ResultEntity();
		ResumenPotencialMaderableDTO resumenPotencialMaderable = new ResumenPotencialMaderableDTO();
		List<PotencialMaderableValoresPromedioDTO> fustalMaderableValoresPromedioList = new ArrayList<>();
		fustalMaderableValoresPromedioList = inventarioCensoForestalDetalleRepository
				.potencialMaderableValoresPromedio(idPlanManejo);

		BigDecimal totalN10a15 = BigDecimal.valueOf(0);
		BigDecimal totalN15a20 = BigDecimal.valueOf(0);
		BigDecimal totalAb10a15 = BigDecimal.valueOf(0);
		BigDecimal totalAb15a20 = BigDecimal.valueOf(0);

		BigDecimal totalArbolesHa = BigDecimal.valueOf(0);
		BigDecimal totalAreabasalHa = BigDecimal.valueOf(0);
		BigDecimal totalVolumenHa = BigDecimal.valueOf(0);

		BigDecimal totalArbolesTipobosque = BigDecimal.valueOf(0);
		BigDecimal totalAreabasalTipobosque = BigDecimal.valueOf(0);
		BigDecimal totalVolumenTipobosque = BigDecimal.valueOf(0);

		// APF INVOCAMOS A PLAN MANEJO GEOMETRIA PARA OBTENER EL AREA PRODUCCION
		// FORESTAL
		ResultClassEntity resultado = new ResultClassEntity();// listarTipoBosquePorBQyCatOrden
		PlanManejoGeometriaTipoBosqueDto dto = new PlanManejoGeometriaTipoBosqueDto();

		dto.setIdPlanManejo(idPlanManejo);
		dto.setCodigoTipoGeometria("TPPARC");
		dto.setCodigoSeccion(typeModule);

		resultado = planManejoGeometriaServiceImpl.listarTipoBosquePorBQyCatOrden(dto);
		List<PlanManejoGeometriaDivisionAdmResponse> listaDivisionAdminintrativa = new ArrayList<>();
		listaDivisionAdminintrativa = (List<PlanManejoGeometriaDivisionAdmResponse>) resultado.getData();
		System.out.println("listaDivisionAdminintrativa.size() FUSTAL: " + listaDivisionAdminintrativa.size());

		for (PotencialMaderableValoresPromedioDTO vpArea : fustalMaderableValoresPromedioList) {
			BigDecimal totalAreaTp = BigDecimal.ZERO;
			for (PlanManejoGeometriaDivisionAdmResponse divisionAdministrativa : listaDivisionAdminintrativa) {
				for (TipoBosqueEntity tipoBosque : divisionAdministrativa.getTipoBosque()) {
					if (tipoBosque.getDescripcion().equals(vpArea.getNombreTipoBosque())) {
						totalAreaTp = totalAreaTp.add(new BigDecimal(tipoBosque.getArea()));
					}
				}
			}
			vpArea.setArea((totalAreaTp.divide(BigDecimal.valueOf(10000.0))).setScale(4, BigDecimal.ROUND_HALF_UP));
		}

		for (PotencialMaderableValoresPromedioDTO vp : fustalMaderableValoresPromedioList) {
			// System.out.println("vp.getArea() fustal: "+vp.getArea());
			// System.out.println("vp.getIdTipoBosque() fustal: "+vp.getIdTipoBosque());

			List<PotencialMaderableValoresPromedioDetalleDTO> fustalMaderableValoresPromedioDetalleList = inventarioCensoForestalDetalleRepository
					.fustalMaderableValoresPromedioDetalle(idPlanManejo, vp.getIdTipoBosque(), vp.getArea());
			for (PotencialMaderableValoresPromedioDetalleDTO vpd : fustalMaderableValoresPromedioDetalleList) {
				totalN10a15 = totalN10a15.add(vpd.getN10a15());
				totalN15a20 = totalN15a20.add(vpd.getN15a20());
				totalAb10a15 = totalAb10a15.add(vpd.getAb10a15());
				totalAb15a20 = totalAb15a20.add(vpd.getAb15a20());

				totalArbolesHa = totalArbolesHa.add(vpd.getArbolesHa());
				totalAreabasalHa = totalAreabasalHa.add(vpd.getAreabasalHa());
				totalVolumenHa = totalVolumenHa.add(vpd.getVolumenHa());

				totalArbolesTipobosque = totalArbolesTipobosque.add(vpd.getArbolesTipobosque());
				totalAreabasalTipobosque = totalAreabasalTipobosque.add(vpd.getAreabasalTipobosque());
				totalVolumenTipobosque = totalVolumenTipobosque.add(vpd.getVolumenTipobosque());
			}
			vp.setPotencialMaderableValoresPromedioDetalleList(fustalMaderableValoresPromedioDetalleList);
		}
		resumenPotencialMaderable.setTotalN10a15(totalN10a15);
		resumenPotencialMaderable.setTotalN15a20(totalN15a20);
		resumenPotencialMaderable.setTotalAb10a15(totalAb10a15);
		resumenPotencialMaderable.setTotalAb15a20(totalAb15a20);

		resumenPotencialMaderable.setTotalArbolesHa(totalArbolesHa);
		resumenPotencialMaderable.setTotalAreabasalHa(totalAreabasalHa);
		resumenPotencialMaderable.setTotalVolumenHa(totalVolumenHa);
		resumenPotencialMaderable.setTotalArbolesTipobosque(totalArbolesTipobosque);
		resumenPotencialMaderable.setTotalAreabasalTipobosque(totalAreabasalTipobosque);
		resumenPotencialMaderable.setTotalVolumenTipobosque(totalVolumenTipobosque);
		resumenPotencialMaderable.setPotencialMaderableValoresPromedioList(fustalMaderableValoresPromedioList);
		// recursosforestales.setRecursosForestalesMaderablesParcelas(recursosforestalesParcelas);
		result.setItem(resumenPotencialMaderable);
		result.setIsSuccess(true);
		result.setMessage("Se lista la información correctamente.");
		return result;
	}

	public ResultEntity resultadosRecursosMaderables(Integer idPlanManejo, String categoria) throws Exception {
		ResultEntity result = new ResultEntity();
		ResumenPotencialMaderableDTO resumenPotencialMaderable = new ResumenPotencialMaderableDTO();
		List<PotencialMaderableValoresPromedioDTO> potencialMaderableValoresPromedioList = new ArrayList<>();
		potencialMaderableValoresPromedioList = inventarioCensoForestalDetalleRepository
				.potencialMaderableValoresPromedio(idPlanManejo);
		BigDecimal totalArbolesHa = BigDecimal.valueOf(0);
		BigDecimal totalAreabasalHa = BigDecimal.valueOf(0);
		BigDecimal totalVolumenHa = BigDecimal.valueOf(0);

		BigDecimal totalArbolesTipobosque = BigDecimal.valueOf(0);
		BigDecimal totalAreabasalTipobosque = BigDecimal.valueOf(0);
		BigDecimal totalVolumenTipobosque = BigDecimal.valueOf(0);
		for (PotencialMaderableValoresPromedioDTO vp : potencialMaderableValoresPromedioList) {
			List<PotencialMaderableValoresPromedioDetalleDTO> potencialMaderableValoresPromedioDetalleList = inventarioCensoForestalDetalleRepository
					.resultadosMaderableValoresPromedioDetalle(idPlanManejo, vp.getIdTipoBosque(), vp.getArea(),
							categoria);
			for (PotencialMaderableValoresPromedioDetalleDTO vpd : potencialMaderableValoresPromedioDetalleList) {
				totalArbolesHa = totalArbolesHa.add(vpd.getArbolesHa());
				totalAreabasalHa = totalAreabasalHa.add(vpd.getAreabasalHa());
				totalVolumenHa = totalVolumenHa.add(vpd.getVolumenHa());

				totalArbolesTipobosque = totalArbolesTipobosque.add(vpd.getArbolesTipobosque());
				totalAreabasalTipobosque = totalAreabasalTipobosque.add(vpd.getAreabasalTipobosque());
				totalVolumenTipobosque = totalVolumenTipobosque.add(vpd.getVolumenTipobosque());
			}
			vp.setPotencialMaderableValoresPromedioDetalleList(potencialMaderableValoresPromedioDetalleList);
		}
		resumenPotencialMaderable.setTotalArbolesHa(totalArbolesHa);
		resumenPotencialMaderable.setTotalAreabasalHa(totalAreabasalHa);
		resumenPotencialMaderable.setTotalVolumenHa(totalVolumenHa);
		resumenPotencialMaderable.setTotalArbolesTipobosque(totalArbolesTipobosque);
		resumenPotencialMaderable.setTotalAreabasalTipobosque(totalAreabasalTipobosque);
		resumenPotencialMaderable.setTotalVolumenTipobosque(totalVolumenTipobosque);
		resumenPotencialMaderable.setPotencialMaderableValoresPromedioList(potencialMaderableValoresPromedioList);
		// recursosforestales.setRecursosForestalesMaderablesParcelas(recursosforestalesParcelas);
		result.setItem(resumenPotencialMaderable);
		result.setIsSuccess(true);
		result.setMessage("Se lista la información correctamente.");
		return result;
	}

	@Override
	public ResultEntity resultadosVolumenCorta(Integer idPlanManejo) throws Exception {
		ResultEntity result = new ResultEntity();
		ResultadoVolumenCortaDTO resultadoVolumenCorta = new ResultadoVolumenCortaDTO();
		List<VolumenCortaDTO> volumenCortaList = new ArrayList<>();
		List<VolumenCortaDetalleDTO> volumenCortaDetalleList = new ArrayList<>();
		volumenCortaList = inventarioCensoForestalDetalleRepository.volumenCorta(idPlanManejo);
		volumenCortaDetalleList = inventarioCensoForestalDetalleRepository.volumenCortaDetalle(idPlanManejo);

		try {
			BigDecimal areaTotal = BigDecimal.valueOf(0);
			if (volumenCortaList.size() == 1) {
				areaTotal = areaTotal.add(volumenCortaList.get(0).getAreaParcela());
			} else {
				for (VolumenCortaDTO vc : volumenCortaList) {
					// if (vc.getAreaFrenteCorta().equals(0)) {
					areaTotal = areaTotal.add(vc.getAreaParcela());
					/*
					 * } else { areaTotal = areaTotal.add(vc.getAreaFrenteCorta()); }
					 */
				}
			}
			resultadoVolumenCorta.setAreaTotal(areaTotal);
			Integer totalArbolesParcela1 = 0;
			BigDecimal totalVolumenParcela1 = BigDecimal.valueOf(0);
			Integer totalArbolesParcela2 = 0;
			BigDecimal totalVolumenParcela2 = BigDecimal.valueOf(0);
			Integer totalArbolesParcela3 = 0;
			BigDecimal totalVolumenParcela3 = BigDecimal.valueOf(0);

			Integer totalArboles = 0;
			BigDecimal totalVolumen = BigDecimal.valueOf(0);

			Integer totalArbolesParcela1FC1 = 0;
			BigDecimal totalVolumenParcela1FC1 = BigDecimal.valueOf(0);
			Integer totalArbolesParcela1FC2 = 0;
			BigDecimal totalVolumenParcela1FC2 = BigDecimal.valueOf(0);
			Integer totalArbolesParcela1FC3 = 0;
			BigDecimal totalVolumenParcela1FC3 = BigDecimal.valueOf(0);

			Integer totalArbolesParcela2FC1 = 0;
			BigDecimal totalVolumenParcela2FC1 = BigDecimal.valueOf(0);
			Integer totalArbolesParcela2FC2 = 0;
			BigDecimal totalVolumenParcela2FC2 = BigDecimal.valueOf(0);
			Integer totalArbolesParcela2FC3 = 0;
			BigDecimal totalVolumenParcela2FC3 = BigDecimal.valueOf(0);

			Integer totalArbolesParcela3FC1 = 0;
			BigDecimal totalVolumenParcela3FC1 = BigDecimal.valueOf(0);
			Integer totalArbolesParcela3FC2 = 0;
			BigDecimal totalVolumenParcela3FC2 = BigDecimal.valueOf(0);
			Integer totalArbolesParcela3FC3 = 0;
			BigDecimal totalVolumenParcela3FC3 = BigDecimal.valueOf(0);
			for (VolumenCortaDetalleDTO vcd : volumenCortaDetalleList) {
				totalArbolesParcela1 = totalArbolesParcela1 + vcd.getArbolParcela1();
				totalVolumenParcela1 = totalVolumenParcela1.add(vcd.getVolumenParcela1());
				totalArbolesParcela2 = totalArbolesParcela2 + vcd.getArbolParcela2();
				totalVolumenParcela2 = totalVolumenParcela2.add(vcd.getVolumenParcela2());
				totalArbolesParcela3 = totalArbolesParcela3 + vcd.getArbolParcela3();
				totalVolumenParcela3 = totalVolumenParcela3.add(vcd.getVolumenParcela3());

				totalArbolesParcela1FC1 = totalArbolesParcela1FC1 + vcd.getArbolPC1FC1();
				totalVolumenParcela1FC1 = totalVolumenParcela1FC1.add(vcd.getVolumenPC1FC1());
				totalArbolesParcela1FC2 = totalArbolesParcela1FC2 + vcd.getArbolPC1FC2();
				totalVolumenParcela1FC2 = totalVolumenParcela1FC2.add(vcd.getVolumenPC1FC2());
				totalArbolesParcela1FC3 = totalArbolesParcela1FC3 + vcd.getArbolPC1FC3();
				totalVolumenParcela1FC3 = totalVolumenParcela1FC3.add(vcd.getVolumenPC1FC3());

				totalArbolesParcela2FC1 = totalArbolesParcela2FC1 + vcd.getArbolPC2FC1();
				totalVolumenParcela2FC1 = totalVolumenParcela2FC1.add(vcd.getVolumenPC2FC1());
				totalArbolesParcela2FC2 = totalArbolesParcela2FC2 + vcd.getArbolPC2FC2();
				totalVolumenParcela2FC2 = totalVolumenParcela2FC2.add(vcd.getVolumenPC2FC2());
				totalArbolesParcela2FC3 = totalArbolesParcela2FC3 + vcd.getArbolPC2FC3();
				totalVolumenParcela2FC3 = totalVolumenParcela2FC3.add(vcd.getVolumenPC2FC3());

				totalArbolesParcela3FC1 = totalArbolesParcela3FC1 + vcd.getArbolPC3FC1();
				totalVolumenParcela3FC1 = totalVolumenParcela3FC1.add(vcd.getVolumenPC3FC1());
				totalArbolesParcela3FC2 = totalArbolesParcela3FC2 + vcd.getArbolPC3FC2();
				totalVolumenParcela3FC2 = totalVolumenParcela3FC2.add(vcd.getVolumenPC3FC2());
				totalArbolesParcela3FC3 = totalArbolesParcela3FC3 + vcd.getArbolPC3FC3();
				totalVolumenParcela3FC3 = totalVolumenParcela3FC3.add(vcd.getVolumenPC3FC3());

				totalArboles = totalArboles + vcd.getTotalArboles();
				totalVolumen = totalVolumen.add(vcd.getTotalVolumen());
			}

			resultadoVolumenCorta.setTotalArbolesParcela1(totalArbolesParcela1);
			resultadoVolumenCorta.setTotalArbolesParcela2(totalArbolesParcela2);
			resultadoVolumenCorta.setTotalArbolesParcela3(totalArbolesParcela3);
			resultadoVolumenCorta.setTotalVolumenParcela1(totalVolumenParcela1);
			resultadoVolumenCorta.setTotalVolumenParcela2(totalVolumenParcela2);
			resultadoVolumenCorta.setTotalVolumenParcela3(totalVolumenParcela3);

			resultadoVolumenCorta.setTotalArbolesParcela1FC1(totalArbolesParcela1FC1);
			resultadoVolumenCorta.setTotalVolumenParcela1FC1(totalVolumenParcela1FC1);
			resultadoVolumenCorta.setTotalArbolesParcela1FC2(totalArbolesParcela1FC2);
			resultadoVolumenCorta.setTotalVolumenParcela1FC2(totalVolumenParcela1FC2);
			resultadoVolumenCorta.setTotalArbolesParcela1FC3(totalArbolesParcela1FC3);
			resultadoVolumenCorta.setTotalVolumenParcela1FC3(totalVolumenParcela1FC3);

			resultadoVolumenCorta.setTotalArbolesParcela2FC1(totalArbolesParcela2FC1);
			resultadoVolumenCorta.setTotalVolumenParcela2FC1(totalVolumenParcela2FC1);
			resultadoVolumenCorta.setTotalArbolesParcela2FC2(totalArbolesParcela2FC2);
			resultadoVolumenCorta.setTotalVolumenParcela2FC2(totalVolumenParcela2FC2);
			resultadoVolumenCorta.setTotalArbolesParcela2FC3(totalArbolesParcela2FC3);
			resultadoVolumenCorta.setTotalVolumenParcela2FC3(totalVolumenParcela2FC3);

			resultadoVolumenCorta.setTotalArbolesParcela3FC1(totalArbolesParcela3FC1);
			resultadoVolumenCorta.setTotalVolumenParcela3FC1(totalVolumenParcela3FC1);
			resultadoVolumenCorta.setTotalArbolesParcela3FC2(totalArbolesParcela3FC2);
			resultadoVolumenCorta.setTotalVolumenParcela3FC2(totalVolumenParcela3FC2);
			resultadoVolumenCorta.setTotalArbolesParcela3FC3(totalArbolesParcela3FC3);
			resultadoVolumenCorta.setTotalVolumenParcela3FC3(totalVolumenParcela3FC3);

			resultadoVolumenCorta.setTotalArboles(totalArboles);
			resultadoVolumenCorta.setTotalVolumen(totalVolumen);

			resultadoVolumenCorta.setVolumenCortaList(volumenCortaList);
			resultadoVolumenCorta.setVolumenCortaDetalleList(volumenCortaDetalleList);
			result.setItem(resultadoVolumenCorta);
			result.setIsSuccess(true);
			result.setMessage("Se lista la información correctamente.");
			log.info("InventarioCensoForestalDetalleServiceImpl - InventarioCensoForestalDetalleServiceImpl: "
					+ result.getMessage());
		} catch (Exception ex) {
			log.error(
					"InventarioCensoForestalDetalleServiceImpl - InventarioCensoForestalDetalleServiceImpl: Ocurrio un error: "
							+ ex);
		}
		return result;
	}

	@Override
	public ResultEntity resultadosEspeciesAbundantes(Integer idPlanManejo, String categoria) throws Exception {
		ResultEntity result = new ResultEntity();
		ResumenEspeciesAbundantesDTO resumenEspeciesAbundantes = new ResumenEspeciesAbundantesDTO();
		List<InventarioEspeciesAbundantesDTO> inventarioEspeciesAbundantesList = new ArrayList<>();
		inventarioEspeciesAbundantesList = inventarioCensoForestalDetalleRepository
				.inventarioEspeciesAbundantes(idPlanManejo, categoria);
		BigDecimal totalArbolesHa = BigDecimal.valueOf(0);
		BigDecimal totalPorcentaje = BigDecimal.valueOf(0);
		for (InventarioEspeciesAbundantesDTO ea : inventarioEspeciesAbundantesList) {
			totalArbolesHa = totalArbolesHa.add(ea.getTotalArbolesHa());
			totalPorcentaje = totalPorcentaje.add(ea.getPorcentajeArboles());
		}
		totalPorcentaje = totalPorcentaje.setScale(0, RoundingMode.HALF_UP);
		resumenEspeciesAbundantes.setTotalArbolesHa(totalArbolesHa);
		resumenEspeciesAbundantes.setTotalPorcentaje(totalPorcentaje);
		resumenEspeciesAbundantes.setInventarioEspeciesAbundantesList(inventarioEspeciesAbundantesList);

		result.setItem(resumenEspeciesAbundantes);
		result.setIsSuccess(true);
		result.setMessage("Se lista la información correctamente.");
		return result;
	}

	@Override
	public ResultEntity eliminarInventarioCensoforestal(Integer idPlanManejo, String tipo, Integer idUsuario)
			throws Exception {
		ResultEntity result = new ResultEntity();
		return inventarioCensoForestalRepository.eliminarInventarioCensoforestal(idPlanManejo, tipo, idUsuario);
	}

	@Override
	public ResultEntity consultarInventarioCensoforestalActivo(Integer idPlanManejo, String tipo) throws Exception {
		ResultEntity result = new ResultEntity();
		return inventarioCensoForestalRepository.consultarInventarioCensoforestalActivo(idPlanManejo, tipo);
	}

	@Override
	public ResultEntity listarEspecieInventarioCensoForestal(Integer idPlanManejo) throws Exception {
		return inventarioCensoForestalRepository.listarEspecieInventarioCensoForestal(idPlanManejo);
	}

	@Override
	public ResultEntity listarIventarioCensoAprovechamientoDetalle(Integer idPlanManejo, String tipoRegistro)
			throws Exception {
		return inventarioCensoForestalDetalleRepository.listarIventarioCensoAprovechamientoDetalle(idPlanManejo,
				tipoRegistro);
	}

	@Override
	public ResultEntity guardarIventarioCensoAprovechamientoDetalle(InventarioCensoAprovechamientoDetalleDto inventario)
			throws Exception {
		return inventarioCensoForestalDetalleRepository.guardarIventarioCensoAprovechamientoDetalle(inventario);
	}

	public ResultEntity eliminarInventarioCensoforestalDema(Integer idPlanManejo, String tipo, Integer idUsuario)
			throws Exception {
		ResultEntity result = new ResultEntity();
		return inventarioCensoForestalRepository.eliminarInventarioCensoforestalDema(idPlanManejo, tipo, idUsuario);
	}

	@Override
	public ResultEntity consultarInventarioCensoforestalActivoDema(Integer idPlanManejo, String tipo) throws Exception {
		ResultEntity result = new ResultEntity();
		return inventarioCensoForestalRepository.consultarInventarioCensoforestalActivoDema(idPlanManejo, tipo);
	}

	@Override
	public ResultEntity GuardarInventarioPmfiCensoForestalDetalleNm(MultipartFile file, Integer idPlanManejo,
			Integer idUsuario) throws Exception {
		ResultEntity result = new ResultEntity();
		List<InventarioForestalEntity.InventarioForestalDetalleEntity> listCensoForestal = new ArrayList<>();
		InventarioForestalEntity.InventarioForestalDetalleEntity entity;

		int filaCelda = 1;
		try {

			File_Util fl = new File_Util();
			int fila = 0;
			int validate = 0;
			String nombreHoja = "Inventario";

			Integer idUsuarioRegistroWeb = 0;

			int numeroFila = 2;
			List<ArrayList<String>> listaExcel = fl.getExcelOne(file, nombreHoja, numeroFila, 1);
			java.text.DateFormat fecha = new java.text.SimpleDateFormat("yyyyMMddHHmmss");
			String codigofecha = "" + fecha.format(new java.util.Date());
			String mensaje = "";
			// filaCelda=numeroFila;

			for (ArrayList obj : listaExcel) {
				fila++;
				if (obj.get(0) == null || obj.get(0).equals(""))
					break;

				entity = new InventarioForestalEntity.InventarioForestalDetalleEntity();

				entity.setParcela(("" + obj.get(2)).isEmpty() ? null : entity.corrigeEntero("" + obj.get(2)));
				entity.setUnidadTrabajo(("" + obj.get(3)).isEmpty() ? null : entity.corrigeEntero("" + obj.get(3)));
				entity.setFaja(("" + obj.get(4)).isEmpty() ? null : "" + obj.get(4));
				entity.setNumeroArbol(("" + obj.get(5)).isEmpty() ? null : entity.corrigeEntero("" + obj.get(5)));

				entity.setCodigoArbol(("" + obj.get(6)).isEmpty() ? null : "" + obj.get(6));
				entity.setCodigoArbolMc(("" + obj.get(7)).isEmpty() ? null : "" + obj.get(7));
				entity.setNombreCientifico(("" + obj.get(8)).isEmpty() ? null : "" + obj.get(8));
				entity.setIdNombreCientifico(("" + obj.get(9)).isEmpty() ? null
						: Integer.parseInt(entity.cadenaRetificadaEnteros("" + obj.get(9))));
				entity.setNombreComun(("" + obj.get(10)).isEmpty() ? null : "" + obj.get(10));
				entity.setIdNombreComun(("" + obj.get(11)).isEmpty() ? null
						: Integer.parseInt(entity.cadenaRetificadaEnteros("" + obj.get(11))));
				entity.setNombreNativo(("" + obj.get(12)).isEmpty() ? null : "" + obj.get(12));
				entity.setFamilia(("" + obj.get(13)).isEmpty() ? null : "" + obj.get(13));
				entity.setProductoTipo(("" + obj.get(14)).isEmpty() ? null : "" + obj.get(14));
				entity.setUnidadMedida(("" + obj.get(15)).isEmpty() ? null : "" + obj.get(15));
				entity.setCantidad(("" + obj.get(16)).isEmpty() ? null : Double.parseDouble("" + obj.get(16)));
				entity.setIdCondicionArbol(("" + obj.get(17)).isEmpty() ? null
						: Integer.parseInt(entity.cadenaRetificadaEnteros(("" + obj.get(17)))));
				entity.setCondicionArbol(("" + obj.get(18)).isEmpty() ? null : "" + obj.get(18));
				entity.setDescripcion(("" + obj.get(19)).isEmpty() ? null : "" + obj.get(19));
				listCensoForestal.add(entity);
				filaCelda++;
			}
			if (listCensoForestal.size() == 0) {
				mensaje = "No se encontró la hoja de Inventario o hay registros que no tienen todos la información correspondiente, revise su archivo excel.";
			}
			if (validate == 0 && listCensoForestal.size() > 0) {
				ResultClassEntity<Integer> responseArchivo = new ResultClassEntity();
				String TipoDocumento = "TDOCINVENNM";
				String codigo = "RUTCACONPGMF";
				try {
					responseArchivo = archivoService.registrarArchivoGeneralCod(file, idUsuario, TipoDocumento, codigo);
					log.info("InventarioCensoForestalDetalleServiceImpl - CargarArchivoGeneralCod: "
							+ responseArchivo.getCodigo(), "Proceso realizado correctamente");
				} catch (Exception e) {
					log.error("InventarioCensoForestalDetalleServiceImpl - CargarArchivoGeneralCod", e.getMessage());
				}
				InventarioCensoForestalEntity inventario = new InventarioCensoForestalEntity();
				if (responseArchivo != null && responseArchivo.getSuccess() != null && responseArchivo.getSuccess()) {
					inventario.setIdArchivo(responseArchivo.getCodigo());
				} else {
					inventario.setIdArchivo(null);
				}
				inventario.setIdInvenCensoForestal(0);
				inventario.setCodigoGeneral("PMFIC");
				inventario.setIdPlanManejo(idPlanManejo);
				inventario.setSubCodigoGeneral("TCENINVNM");
				inventario.setIdUsuarioRegistro(idUsuario);
				inventario.setCodigoMetodocarga('P');
				ResultEntity responseCenso = new ResultEntity();
				responseCenso = inventarioCensoForestalDetalleRepository.GuardarInvenCensoFore(inventario);
				for (InventarioForestalEntity.InventarioForestalDetalleEntity item : listCensoForestal) {
					item.setIdInventarioCensoForestal(responseCenso.getCodigo());
				}
				ResultEntity responseListaCenso = new ResultEntity<>();
				long cantidadRegistrados = 0;
				DMLEntity respuesta2 = this.repositorio2.insertarDetalleNoMaderablePorLote(this.dataSource, idUsuario,
						listCensoForestal);

				/*
				 * responseListaCenso = inventarioCensoForestalDetalleRepository
				 * .GuardarInventarioCensoForestalDetalleTypeNM(listCensoForestal,
				 * idPlanManejo);
				 */
				cantidadRegistrados = Arrays.stream(respuesta2.getIds()).boxed().collect(Collectors.toList()).stream()
						.filter(t -> t == 1).count();

				/*
				 * responseListaCenso = inventarioCensoForestalDetalleRepository
				 * .GuardarInventarioCensoForestalDetalleTypeNM(listCensoForestal,
				 * idPlanManejo);
				 */

				if (cantidadRegistrados == listCensoForestal.size()) {
					mensaje = "El inventario se registró correctamente.";
					result.setIsSuccess(true);
					result.setMessage(mensaje);
					inventarioCensoForestalDetalleRepository.inventarioCensoCalcular(idPlanManejo,
							responseCenso.getCodigo());
				} else {
					result.setIsSuccess(false);
					result.setMessage("No se registro." + responseListaCenso.getMessage());
				}
			} else {
				result.setIsSuccess(false);
				result.setMessage("" + mensaje);
			}

		} catch (QueryTimeoutException e) {
			// Handle the timeout exception
			result.setIsSuccess(false);
			result.setMessage("Ocurrió un error. " + e.getMessage());
			log.error(
					"InventarioCensoForestalDetalleServiceImpl - GuardarInventarioCensoForestalDetalle QueryTimeoutException:"
							+ e.getMessage());
		} catch (Exception e) {
			result.setIsSuccess(false);
			result.setMessage(
					"Ocurrió un error al cargar la data del excel, contacte con el administrador del sistema.");
			log.error("InventarioCensoForestalDetalleServiceImpl - GuardarInventarioCensoForestalDetalle Exception: "
					+ e.getMessage());
		} /*
			 * catch (QueryTimeoutException e) { //Handle the timeout exception }
			 */
		return result;
	}

	@Override
	public ResultEntity GuardarCensoPmfiCensoForestalDetalleNm(MultipartFile file, Integer idPlanManejo,
			Integer idUsuario, String tipoPlan) throws Exception {
		ResultEntity result = new ResultEntity();
		List<InventarioForestalEntity.InventarioForestalDetalleEntity> listCensoForestal = new ArrayList<>();
		InventarioForestalEntity.InventarioForestalDetalleEntity entity;

		int filaCelda = 1;
		try {

			File_Util fl = new File_Util();
			int fila = 0;
			int validate = 0;
			String nombreHoja = "Inventario";

			Integer idUsuarioRegistroWeb = 0;

			int numeroFila = 2;
			List<ArrayList<String>> listaExcel = fl.getExcelOne(file, nombreHoja, numeroFila, 1);
			java.text.DateFormat fecha = new java.text.SimpleDateFormat("yyyyMMddHHmmss");
			String codigofecha = "" + fecha.format(new java.util.Date());
			String mensaje = "";
			// filaCelda=numeroFila;
			for (ArrayList obj : listaExcel) {
				fila++;
				if (obj.size() == 0)
					break;
				if (obj.get(0) == null || obj.get(0).equals(""))
					break;

				entity = new InventarioForestalEntity.InventarioForestalDetalleEntity();
				entity.setParcela(("" + obj.get(2)).isEmpty() ? null : entity.corrigeEntero("" + obj.get(2)));
				entity.setUnidadTrabajo(("" + obj.get(3)).isEmpty() ? null : entity.corrigeEntero("" + obj.get(3)));
				entity.setFaja(("" + obj.get(4)).isEmpty() ? null : "" + obj.get(4));
				entity.setNumeroArbol(("" + obj.get(5)).isEmpty() ? null : entity.corrigeEntero("" + obj.get(5)));

				entity.setCodigoArbol(("" + obj.get(6)).isEmpty() ? null : "" + obj.get(6));
				entity.setCodigoArbolMc(("" + obj.get(7)).isEmpty() ? null : "" + obj.get(7));
				entity.setNombreCientifico(("" + obj.get(8)).isEmpty() ? null : "" + obj.get(8));
				entity.setIdNombreCientifico(("" + obj.get(9)).isEmpty() ? null
						: Integer.parseInt(entity.cadenaRetificadaEnteros("" + obj.get(9))));
				entity.setNombreComun(("" + obj.get(10)).isEmpty() ? null : "" + obj.get(10));
				entity.setIdNombreComun(("" + obj.get(11)).isEmpty() ? null
						: Integer.parseInt(entity.cadenaRetificadaEnteros("" + obj.get(11))));
				entity.setNombreNativo(("" + obj.get(12)).isEmpty() ? null : "" + obj.get(12));
				entity.setFamilia(("" + obj.get(13)).isEmpty() ? null : "" + obj.get(13));
				entity.setProductoTipo(("" + obj.get(14)).isEmpty() ? null : "" + obj.get(14));
				entity.setUnidadMedida(("" + obj.get(15)).isEmpty() ? null : "" + obj.get(15));
				entity.setCantidad(("" + obj.get(16)).isEmpty() ? null : Double.parseDouble("" + obj.get(16)));
				entity.setIdCondicionArbol(("" + obj.get(17)).isEmpty() ? null
						: Integer.parseInt(entity.cadenaRetificadaEnteros(("" + obj.get(17)))));
				entity.setCondicionArbol(("" + obj.get(18)).isEmpty() ? null : "" + obj.get(18));
				entity.setDescripcion(("" + obj.get(19)).isEmpty() ? null : "" + obj.get(19));
				listCensoForestal.add(entity);
				filaCelda++;
			}
			if (listCensoForestal.size() == 0) {
				mensaje = "No se encontró la hoja de Inventario o hay registros que no tienen todos la información correspondiente, revise su archivo excel.";
			}
			if (validate == 0 && listCensoForestal.size() > 0) {
				ResultClassEntity<Integer> responseArchivo = new ResultClassEntity();
				String TipoDocumento = "TDOCINVENNM";
				String codigo = "RUTCACONPGMF";
				try {
					responseArchivo = archivoService.registrarArchivoGeneralCod(file, idUsuario, TipoDocumento, codigo);
					log.info("InventarioCensoForestalDetalleServiceImpl - CargarArchivoGeneralCod: "
							+ responseArchivo.getCodigo(), "Proceso realizado correctamente");
				} catch (Exception e) {
					log.error("InventarioCensoForestalDetalleServiceImpl - CargarArchivoGeneralCod", e.getMessage());
				}
				InventarioCensoForestalEntity inventario = new InventarioCensoForestalEntity();
				if (responseArchivo != null && responseArchivo.getSuccess() != null && responseArchivo.getSuccess()) {
					inventario.setIdArchivo(responseArchivo.getCodigo());
				} else {
					inventario.setIdArchivo(null);
				}
				inventario.setIdInvenCensoForestal(0);
				inventario.setCodigoGeneral(tipoPlan);
				inventario.setIdPlanManejo(idPlanManejo);
				inventario.setSubCodigoGeneral("TCENCENNM");
				inventario.setIdUsuarioRegistro(idUsuario);
				inventario.setCodigoMetodocarga('P');
				ResultEntity responseCenso = new ResultEntity();
				responseCenso = inventarioCensoForestalDetalleRepository.GuardarInvenCensoFore(inventario);
				for (InventarioForestalEntity.InventarioForestalDetalleEntity item : listCensoForestal) {
					item.setIdInventarioCensoForestal(responseCenso.getCodigo());
				}

				ResultEntity responseListaCenso = new ResultEntity<>();
				long cantidadRegistrados = 0;
				DMLEntity respuesta2 = this.repositorio2.insertarDetalleNoMaderablePorLote(this.dataSource, idUsuario,
						listCensoForestal);

				/*
				 * responseListaCenso = inventarioCensoForestalDetalleRepository
				 * .GuardarInventarioCensoForestalDetalleTypeNM(listCensoForestal,
				 * idPlanManejo);
				 */
				cantidadRegistrados = Arrays.stream(respuesta2.getIds()).boxed().collect(Collectors.toList()).stream()
						.filter(t -> t == 1).count();

				if (cantidadRegistrados == listCensoForestal.size()) {

					mensaje = "El inventario se registró correctamente.";
					result.setIsSuccess(true);
					result.setMessage(mensaje);
					inventarioCensoForestalDetalleRepository.inventarioCensoCalcular(idPlanManejo,
							responseCenso.getCodigo());
				} else {
					result.setIsSuccess(false);
					result.setMessage("No se registro." + responseListaCenso.getMessage());
				}
			} else {
				result.setIsSuccess(false);
				result.setMessage("" + mensaje);
			}

		} catch (QueryTimeoutException e) {
			// Handle the timeout exception
			result.setIsSuccess(false);
			result.setMessage("Ocurrió un error3. " + e.getMessage());
			log.error(
					"InventarioCensoForestalDetalleServiceImpl - GuardarCensoPmfiCensoForestalDetalleNm QueryTimeoutException:"
							+ e.getMessage());
		} catch (Exception e) {
			result.setIsSuccess(false);
			result.setMessage("Ocurrió un error4. " + e.getMessage());
			log.error("InventarioCensoForestalDetalleServiceImpl - GuardarCensoPmfiCensoForestalDetalleNm Exception: "
					+ e.getMessage());
		} /*
			 * catch (QueryTimeoutException e) { //Handle the timeout exception }
			 */
		return result;
	}

	@Override
	public ResultEntity listarInventario(Integer idPlanManejo, String tipo) throws Exception {
		ResultEntity result = inventarioCensoForestalRepository.consultarInventarioCensoforestalActivo(idPlanManejo,
				tipo);
		List<InventarioCensoForestalEntity> data = new ArrayList<>();
		if (result != null && result.getData() != null) {
			data = result.getData();
		}

		if (data != null && !data.isEmpty()) {
			for (InventarioCensoForestalEntity e : data) {
				e.setLista(inventarioCensoForestalDetalleRepository
						.listarInventarioCensoForestalDetalle(e.getIdInvenCensoForestal()));
			}
		}

		ResultEntity re = new ResultEntity<>();
		re.setIsSuccess(true);
		re.setMessage("Se lista la información correctamente.");
		re.setData(data);

		return re;
	}

	@Override
	public ResultEntity listarEspecieSincronizado(Integer idPlanManejo) throws Exception {
		return inventarioCensoForestalRepository.listarEspecieSincronizado(idPlanManejo);
	}

	@Override
	public ResultEntity guardarInventarioCensoForestalDetallePMFI(MultipartFile file, Integer idPlanManejo,
																   Integer idUsuario, InventarioCensoForestalValidarRequest validacionesDto, String tipoPlan)
			throws Exception {
		ResultEntity result = new ResultEntity();
		List<InventarioForestalEntity.InventarioForestalDetalleEntity> listCensoForestal = new ArrayList<>();
		InventarioForestalEntity.InventarioForestalDetalleEntity inventarioCensoForestalDetalleEntity;

		ResultClassEntity<Integer> responseArchivo = new ResultClassEntity();
		String TipoDocumento = "TDOCINVEN";
		String codigo = "RUTCACONPGMF";
		TransactionDefinition definition = null;
		TransactionStatus status = null;
		try {
			responseArchivo = archivoService.registrarArchivoGeneralCod(file, idUsuario, TipoDocumento, codigo);
			log.info("InventarioCensoForestalDetalleServiceImpl - CargarArchivoGeneralCod: "
					+ responseArchivo.getCodigo(), "Proceso realizado correctamente");
		} catch (Exception e) {
			result.setIsSuccess(false);
			result.setMessage("Ocurrió un error. " + e.getMessage());
			log.error("InventarioCensoForestalDetalleServiceImpl - CargarArchivoGeneralCod", e.getMessage());
			return result;
		}

		int filaCelda = 1;
		try {

			File_Util fl = new File_Util();
			int fila = 0;
			int validate = 0;
			validacionesDto.setResultadoFinal(true);
			String nombreHoja = "Inventario";
			// List<ArrayList<String>> listaExcelCabecera= fl.getExcel(file, nombreHoja,
			// numeroFilaCabecera, 1);
			// CensoForestalDetalleEntity tempotal = new CensoForestalDetalleEntity();
			Integer idUsuarioRegistroWeb = 0;
			// Integer
			// idPlanManejo=Integer.parseInt(tempotal.cadenaRetificadaEnteros(""+listaExcelCabecera.get(0).get(2).trim()));
			// System.out.println("idPlanDeManejo
			// "+tempotal.cadenaRetificadaEnteros(""+listaExcelCabecera.get(0).get(2)));
			// System.out.println("tipoCensoForestal "+ listaExcelCabecera.get(0).get(2));
			// Integer
			// idPlanDeManejo=Integer.parseInt(tempotal.cadenaRetificadaEnteros(""+listaExcelCabecera.get(0).get(2)));
			// String tipoCensoForestal=""+ listaExcelCabecera.get(0).get(2);
			int numeroFila = 2;
			List<ArrayList<String>> listaExcel = fl.getExcelOne(file, nombreHoja, numeroFila, 1);
 			java.text.DateFormat fecha = new java.text.SimpleDateFormat("yyyyMMddHHmmss");
			String codigofecha = "" + fecha.format(new java.util.Date());
			String mensaje = "";
			// filaCelda=numeroFila;
			InventarioCensoForestalEntity inventario = new InventarioCensoForestalEntity();
			if (responseArchivo.getSuccess()) {
				inventario.setIdArchivo(responseArchivo.getCodigo());
			} else {
				inventario.setIdArchivo(null);
			}
			inventario.setIdInvenCensoForestal(0);
			inventario.setCodigoGeneral("PMFI");
			inventario.setIdPlanManejo(idPlanManejo);
			inventario.setSubCodigoGeneral("TCENINVNM");
			inventario.setIdUsuarioRegistro(idUsuario);
			inventario.setCodigoMetodocarga('P');
			ResultEntity responseCenso = new ResultEntity();
			responseCenso = inventarioCensoForestalDetalleRepository.GuardarInvenCensoFore(inventario);
			System.out.println("---::: " + responseCenso.getCodigo());

			for (ArrayList obj : listaExcel) {
				fila++;
				if (obj.get(0) == null || obj.get(0).equals(""))
					break;

				inventarioCensoForestalDetalleEntity = new InventarioForestalEntity.InventarioForestalDetalleEntity();
				// System.out.println("censoFo gg ");
				inventarioCensoForestalDetalleEntity.setIdInventarioCensoForestal(responseCenso.getCodigo());
				inventarioCensoForestalDetalleEntity.setCorrelativo(("" + obj.get(0)).isEmpty() ? null
						: Integer.parseInt(inventarioCensoForestalDetalleEntity.corrigeEntero("" + obj.get(0))));

				//inventarioCensoForestalDetalleEntity
					//	.setTipoBosque(("" + obj.get(2)).isEmpty() ? null : "" + obj.get(2));

				inventarioCensoForestalDetalleEntity.setParcela(("" + obj.get(2)).isEmpty() ? null
						: "" + inventarioCensoForestalDetalleEntity.corrigeEntero("" + obj.get(2)));

				// : Integer.parseInt(
				// inventarioCensoForestalDetalleEntity.cadenaRetificadaEnteros("" +
				// obj.get(3))));
				inventarioCensoForestalDetalleEntity.setUnidadTrabajo(("" + obj.get(3)).isEmpty() ? null
						: "" + inventarioCensoForestalDetalleEntity.corrigeEntero("" + obj.get(3)));
				// : Integer.parseInt(
				// inventarioCensoForestalDetalleEntity.cadenaRetificadaEnteros("" +
				// obj.get(4))));

				inventarioCensoForestalDetalleEntity
						.setFaja(("" + obj.get(4)).isEmpty() ? null : "" + obj.get(4));

				inventarioCensoForestalDetalleEntity
						.setNumeroArbol(("" + obj.get(5)).isEmpty() ? null : "" + obj.get(5));
				// :
				// Double.parseDouble(inventarioCensoForestalDetalleEntity.cadenaRetificadaEnteros(""+obj.get(5))));

				inventarioCensoForestalDetalleEntity.setAreaArboles(null);
				inventarioCensoForestalDetalleEntity
						.setNombreCientifico(("" + obj.get(8)).isEmpty() ? null : "" + obj.get(8));

				inventarioCensoForestalDetalleEntity.setIdNombreCientifico(("" + obj.get(7)).isEmpty() ? null
						: Integer.parseInt(
						inventarioCensoForestalDetalleEntity.cadenaRetificadaEnteros("" + obj.get(7))));
				inventarioCensoForestalDetalleEntity
						.setNombreComun(("" + obj.get(8)).isEmpty() ? null : "" + obj.get(8));
				inventarioCensoForestalDetalleEntity.setIdNombreComun(("" + obj.get(9)).isEmpty() ? null
						: Integer.parseInt(
						inventarioCensoForestalDetalleEntity.cadenaRetificadaEnteros("" + obj.get(9))));
				inventarioCensoForestalDetalleEntity
						.setNombreNativo(("" + obj.get(10)).isEmpty() ? null : "" + obj.get(10));
				inventarioCensoForestalDetalleEntity.setFamilia(("" + obj.get(11)).isEmpty() ? null : "" + obj.get(11));
				inventarioCensoForestalDetalleEntity
						.setDmc(("" + obj.get(13)).isEmpty() ? null : Double.parseDouble("" + obj.get(12)));
				inventarioCensoForestalDetalleEntity
						.setDap(("" + obj.get(13)).isEmpty() ? null : Double.parseDouble("" + obj.get(13)));
				inventarioCensoForestalDetalleEntity
						.setAlturaComercial(("" + obj.get(14)).isEmpty() ? null : Double.parseDouble("" + obj.get(14)));
				inventarioCensoForestalDetalleEntity
						.setAlturalTotal(("" + obj.get(15)).isEmpty() ? null : Double.parseDouble("" + obj.get(15)));
				inventarioCensoForestalDetalleEntity
						.setFactorForma(("" + obj.get(16)).isEmpty() ? null : Double.parseDouble("" + obj.get(16)));
				inventarioCensoForestalDetalleEntity
						.setCodigoCalidadFuste(("" + obj.get(17)).isEmpty() ? null
								: inventarioCensoForestalDetalleEntity.corrigeEntero("" + obj.get(17)));
				inventarioCensoForestalDetalleEntity
						.setCalidadFuste(("" + obj.get(18)).isEmpty() ? null : ("" + obj.get(18)).trim());
				inventarioCensoForestalDetalleEntity.setIdCategoriaVegetacion(("" + obj.get(19)).isEmpty() ? null
						: Integer.parseInt(
						inventarioCensoForestalDetalleEntity.cadenaRetificadaEnteros("" + obj.get(19))));
				inventarioCensoForestalDetalleEntity
						.setCategoriaVegetacion(("" + obj.get(20)).isEmpty() ? null : ("" + obj.get(20)).trim());
				inventarioCensoForestalDetalleEntity.setIdUsuario(idUsuario);

				List<InventarioForestalEntity> itemsBloque = repositorio2.obtenerBloqueByUM(dataSource, idPlanManejo,
						inventarioCensoForestalDetalleEntity.getParcela());
				if (itemsBloque.size() > 0) {
					if (itemsBloque.get(0).getDetalle().getBloque() != null) {
						inventarioCensoForestalDetalleEntity.setBloque(itemsBloque.get(0).getDetalle().getBloque());
					}
				}

				/** VALIDACIONES INICIO **/
				/*if (obj.get(0) != null && !obj.get(0).equals("")) {
					if (inventarioCensoForestalDetalleEntity.getCalidadFuste() != null) {
						if (!validacionesDto.getCalidadFustes()
								.contains(inventarioCensoForestalDetalleEntity.getCalidadFuste())) {
							validacionesDto.getCalidadFustesIncorrectos()
									.add(inventarioCensoForestalDetalleEntity.getCorrelativo().toString());
							validacionesDto.setResultadoFinal(false);
						}
					} else {
						validacionesDto.getCalidadFustesIncorrectos()
								.add(inventarioCensoForestalDetalleEntity.getCorrelativo().toString());
						validacionesDto.setResultadoFinal(false);
					}
					if (inventarioCensoForestalDetalleEntity.getCodigoCalidadFuste() != null) {
						if (!validacionesDto.getIdCalidadFustes()
								.contains(inventarioCensoForestalDetalleEntity.getCodigoCalidadFuste())) {
							validacionesDto.getIdCalidadFustesIncorrectos()
									.add(inventarioCensoForestalDetalleEntity.getCorrelativo().toString());
							validacionesDto.setResultadoFinal(false);
						}
					} else {
						validacionesDto.getIdCalidadFustesIncorrectos()
								.add(inventarioCensoForestalDetalleEntity.getCorrelativo().toString());
						validacionesDto.setResultadoFinal(false);
					}
					if (inventarioCensoForestalDetalleEntity.getCategoriaVegetacion() != null) {
						if (!validacionesDto.getCategoriaVegetacions()
								.contains(inventarioCensoForestalDetalleEntity.getCategoriaVegetacion())) {
							validacionesDto.getCategoriaVegetacionesIncorrectos()
									.add(inventarioCensoForestalDetalleEntity.getCorrelativo().toString());
							validacionesDto.setResultadoFinal(false);
						}
					} else {
						validacionesDto.getCategoriaVegetacionesIncorrectos()
								.add(inventarioCensoForestalDetalleEntity.getCorrelativo().toString());
						validacionesDto.setResultadoFinal(false);
					}
					if (inventarioCensoForestalDetalleEntity.getIdCategoriaVegetacion() != null) {
						if (!validacionesDto.getIdCategoriaVegetacions()
								.contains(inventarioCensoForestalDetalleEntity.getIdCategoriaVegetacion().toString())) {
							validacionesDto.getIdCategoriaVegetacionesIncorrectos()
									.add(inventarioCensoForestalDetalleEntity.getCorrelativo().toString());
							validacionesDto.setResultadoFinal(false);
						}
					} else {
						validacionesDto.getIdCategoriaVegetacionesIncorrectos()
								.add(inventarioCensoForestalDetalleEntity.getCorrelativo().toString());
						validacionesDto.setResultadoFinal(false);
					}

					if (inventarioCensoForestalDetalleEntity.getParcela() != null) {
					} else {
						validacionesDto.getNullUnidadMuestreo()
								.add(inventarioCensoForestalDetalleEntity.getCorrelativo().toString());
						validacionesDto.setResultadoFinal(false);
					}

					if (inventarioCensoForestalDetalleEntity.getDap() != null) {
						if (inventarioCensoForestalDetalleEntity.getDap() > 200) {
							System.out.println("MAYO DAP: " + inventarioCensoForestalDetalleEntity.getDap());
							validacionesDto.getDapMayores()
									.add(inventarioCensoForestalDetalleEntity.getCorrelativo().toString());
							validacionesDto.setResultadoFinal(false);
						}
					} else {
						validacionesDto.getNullDap()
								.add(inventarioCensoForestalDetalleEntity.getCorrelativo().toString());
						validacionesDto.setResultadoFinal(false);
					}

					if (inventarioCensoForestalDetalleEntity.getAlturaComercial() != null) {
						if (inventarioCensoForestalDetalleEntity.getAlturaComercial() >= 35) {
							validacionesDto.getAlturaComercialmayores()
									.add(inventarioCensoForestalDetalleEntity.getCorrelativo().toString());
							//
							 // if(tipoPlan.equals("PGMF")){
							  //validacionesDto.setAlertResultadoFinal(false);
							 //}else{
							 //
							mensaje = mensaje + "," + filaCelda;

							// validacionesDto.setAlertResultadoFinal(false);
						}
					} else {
						validacionesDto.getNullAlturacomercial()
								.add(inventarioCensoForestalDetalleEntity.getCorrelativo().toString());
						validacionesDto.setResultadoFinal(false);
					}

					if (inventarioCensoForestalDetalleEntity.getFactorForma() > 0) {

					} else {
						validacionesDto.getNullFactorForma()
								.add(inventarioCensoForestalDetalleEntity.getCorrelativo().toString());
						validacionesDto.setResultadoFinal(false);
					}

					if (inventarioCensoForestalDetalleEntity.getIdNombreCientifico() > 0) {

					} else {
						validacionesDto.getIdCientificosIncorrectos()
								.add(inventarioCensoForestalDetalleEntity.getCorrelativo().toString());
						validacionesDto.setResultadoFinal(false);
					}

					if (inventarioCensoForestalDetalleEntity.getIdNombreComun() >= 0) {

					} else {
						validacionesDto.getIdComunesIncorrectos()
								.add(inventarioCensoForestalDetalleEntity.getCorrelativo().toString());
						validacionesDto.setResultadoFinal(false);
					}

				}*/
				/** VALIDACIONES FIN **/

				listCensoForestal.add(inventarioCensoForestalDetalleEntity);
				filaCelda++;
			}

			if (validacionesDto.getResultadoFinal() == true && listCensoForestal.size() > 0) {

				if (validacionesDto.getAlturaComercialmayores().size() > 0) {
					mensaje = "La altura comercial no puede ser mayor o igual a 35 metros, filas: " + mensaje;
					validacionesDto.setAlertResultadoFinal(false);
				}
				ResultEntity responseListaCenso = new ResultEntity<>();
				// responseListaCenso=RegistrarIndividualCensoForestalDetalle(listCensoForestal);
				long cantidadRegistrados = 0;
				/*
				 * definition = new DefaultTransactionDefinition();
				 * status = this.transactionManager.getTransaction(definition);
				 */
				DMLEntity respuesta2 = this.repositorio2.insertarDetalleInventarioPorLote2(this.dataSource, idUsuario,
						listCensoForestal, idPlanManejo);

				cantidadRegistrados = Arrays.stream(respuesta2.getIds()).boxed().collect(Collectors.toList()).stream()
						.filter(t -> t == 1).count();
				/*
				 * if (cantidadRegistrados == listCensoForestal.size())
				 * this.transactionManager.commit(status);
				 * else
				 * this.transactionManager.rollback(status);
				 */
				if (cantidadRegistrados == listCensoForestal.size()) {
					if (mensaje.equals("")) {
						mensaje = "El inventario se registró correctamente.";
					} else {
						mensaje = "El inventario se registró correctamente, con las siguientes alertas; " + mensaje;
						result.setItem(validacionesDto);
					}
					inventarioCensoForestalDetalleRepository.inventarioCensoCalcular(idPlanManejo,
							responseCenso.getCodigo());
					result.setIsSuccess(true);
					result.setMessage(mensaje);
				} else {
					result.setIsSuccess(false);
					result.setItem(validacionesDto);
					result.setMessage("No se registro el Inventario, revise los datos ingresados y cargue nuevamente.");
				}

			} else {
				result.setIsSuccess(false);
				result.setItem(validacionesDto);
				result.setMessage(
						"Se alertaron datos que requieren ser subsanados, revise los datos ingresados y cargue nuevamente.");
				return result;
			}
			result.setCodigo(responseArchivo.getCodigo());

		} catch (QueryTimeoutException e) {
			// Handle the timeout exception
			result.setIsSuccess(false);
			result.setMessage("Ocurrió un error, se esperó mucho tiempo para la ejecución. " + e.getMessage());
			log.error(
					"InventarioCensoForestalDetalleServiceImpl - GuardarInventarioCensoForestalDetalle QueryTimeoutException:"
							+ e.getMessage());
		} catch (Exception e) {
			result.setIsSuccess(false);
			result.setMessage("Ocurrió un error al guardar el inventario. " + e.getMessage());
			log.error("InventarioCensoForestalDetalleServiceImpl - GuardarInventarioCensoForestalDetalle Exception: "
					+ e.getMessage());
		} /*
		 * catch (QueryTimeoutException e) { //Handle the timeout exception }
		 */
		return result;
	}
}
