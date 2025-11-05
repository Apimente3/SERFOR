package pe.gob.serfor.mcsniffs.service.planmanejo.impl;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

import org.apache.logging.log4j.LogManager;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import pe.gob.serfor.mcsniffs.dto.titulohabilitante.TituloHabilitantePorPlanManejoResponse;
import pe.gob.serfor.mcsniffs.entity.ResultClassEntity;
import pe.gob.serfor.mcsniffs.entity.titulohabilitante.TituloHabilitanteEntity;
import pe.gob.serfor.mcsniffs.repository.PlanManejoGeometriaRepository;
import pe.gob.serfor.mcsniffs.repository.planmanejo.PlanManejoRepository;
import pe.gob.serfor.mcsniffs.service.impl.BaseService;
import pe.gob.serfor.mcsniffs.service.planmanejo.PlanManejoService;

@Service("PlanManejoServiceNuevo")
public class PlanManejoServiceImpl extends BaseService implements PlanManejoService {
	private static final org.apache.logging.log4j.Logger log = LogManager.getLogger(PlanManejoServiceImpl.class);
	@Autowired
	private PlanManejoRepository repositorio;

	@Override
	public ResultClassEntity<TituloHabilitantePorPlanManejoResponse> encontrarTituloHabilitantes(Integer id,
			Boolean esPrincipal) {
		ResultClassEntity respuesta = new ResultClassEntity();
		respuesta.setSuccess(true);
		try {
			List<TituloHabilitanteEntity> items = this.repositorio.encontrarTituloHabilitantes(dataSource, id);
			if (items.isEmpty() == false) {
				if (esPrincipal == true)
					items = items.stream().filter(t -> t.getEsPrincipal().equals(true)).collect(Collectors.toList());
				TituloHabilitantePorPlanManejoResponse dto = new TituloHabilitantePorPlanManejoResponse();
				dto.setId(id);
				if (items.size() == 1) {
					TituloHabilitanteEntity item = items.get(0);
					TituloHabilitantePorPlanManejoResponse.TituloHabilitante dtoDetalle = this
							.mapearTituloHabilitante(item);
					dto.setTituloHabilitante(dtoDetalle);
					dto.setTituloHabilitantes(null);

				} else {
					for (TituloHabilitanteEntity item : items) {
						TituloHabilitantePorPlanManejoResponse.TituloHabilitante dtoDetalle = this
								.mapearTituloHabilitante(item);
						dto.getTituloHabilitantes().add(dtoDetalle);
					}
				}
				respuesta.setData(dto);
			} else {
				respuesta.setMessage("No se ha encontrado título de hablitantes asociados");
				respuesta.setSuccess(false);
			}
		} catch (Exception ex) {
			log.error("PlanManejoService - encontrarTituloHabilitantes", ex);
			respuesta.setSuccess(false);
			respuesta.setMessage("Error al registrar plan manejo geometria.");
		}
		return respuesta;
	}

	private TituloHabilitantePorPlanManejoResponse.TituloHabilitante mapearTituloHabilitante(
			TituloHabilitanteEntity item) {
		TituloHabilitantePorPlanManejoResponse.TituloHabilitante dtoDetalle = new TituloHabilitantePorPlanManejoResponse.TituloHabilitante();
		dtoDetalle.setId(item.getId());
		dtoDetalle.setCodigo(item.getCodigo());
		dtoDetalle.setEstado(item.getEstado());
		dtoDetalle.setCodigoEstado(item.getCodigoEstaod());
		dtoDetalle.setTipo(item.getTipo());
		dtoDetalle.setAprovechamiento(item.getAprovechamiento());
		dtoDetalle.setEsPrincipal(item.getEsPrincipal());
		dtoDetalle.setAreaTotal(item.getAreaTotal());
		dtoDetalle.getTitular().setNombreCompleto(item.getTitular().getNombreCompleto());
		dtoDetalle.getTitular().setNumeroDocumento(item.getTitular().getNumeroDocumento());
		dtoDetalle.getTitular().setTipoRelacion(item.getTitular().getTipoRelacion());
		dtoDetalle.getPlanManejo().setId(item.getPlanManejo().getId());
		dtoDetalle.getPlanManejo().setPadreId(item.getPlanManejo().getPadre().getId());
		dtoDetalle.getPlanManejo().setCorrelativo(item.getPlanManejo().getCorrelativo());
		dtoDetalle.getPlanManejo().setTipo(item.getPlanManejo().getTipo());
		dtoDetalle.getPlanManejo().setNumeroAnios(item.getPlanManejo().getNumeroAnios());
		dtoDetalle.getUbigeo().setCodigo(item.getUbigeo().getUbigeo().getUbigeo().getCodigo());
		dtoDetalle.getUbigeo().setDepartamento(item.getUbigeo().getNombre());
		dtoDetalle.getUbigeo().setProvincia(item.getUbigeo().getUbigeo().getNombre());
		dtoDetalle.getUbigeo().setDistrito(item.getUbigeo().getUbigeo().getUbigeo().getNombre());
		return dtoDetalle;
	}

}
