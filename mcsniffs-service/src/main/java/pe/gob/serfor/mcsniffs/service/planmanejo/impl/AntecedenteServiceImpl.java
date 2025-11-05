package pe.gob.serfor.mcsniffs.service.planmanejo.impl;

import java.util.ArrayList;
import java.util.List;

import org.apache.logging.log4j.LogManager;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.TransactionDefinition;
import org.springframework.transaction.TransactionStatus;
import org.springframework.transaction.support.DefaultTransactionDefinition;

import pe.gob.serfor.mcsniffs.dto.planmanejo.AntecedenteRequest;
import pe.gob.serfor.mcsniffs.dto.planmanejo.AntecedenteResponse;
import pe.gob.serfor.mcsniffs.dto.planmanejo.EliminarRequest;
import pe.gob.serfor.mcsniffs.dto.planmanejo.InfraestructuraRequest;
import pe.gob.serfor.mcsniffs.entity.BaseEntity;
import pe.gob.serfor.mcsniffs.entity.ResultClassEntity;
import pe.gob.serfor.mcsniffs.entity.Dto.PlanManejo.PlanManejoGeometriaEspacialDto;
import pe.gob.serfor.mcsniffs.entity.planmanejo.AntecedenteEntity;
import pe.gob.serfor.mcsniffs.entity.planmanejo.CaracterizacionEntity;
import pe.gob.serfor.mcsniffs.entity.planmanejo.InfraestructuraEntity;
import pe.gob.serfor.mcsniffs.repository.planmanejo.AntecedenteRepository;
import pe.gob.serfor.mcsniffs.service.impl.BaseService;
import pe.gob.serfor.mcsniffs.service.planmanejo.AntecedenteService;

@Service
public class AntecedenteServiceImpl extends BaseService implements AntecedenteService {
	private static final org.apache.logging.log4j.Logger log = LogManager.getLogger(AntecedenteService.class);
	@Autowired
	private AntecedenteRepository repositorio;

	@Override
	public ResultClassEntity<?> guardar(List<AntecedenteRequest> dto) {
		ResultClassEntity resultado = new ResultClassEntity<>();
		resultado.setSuccess(true);
		TransactionDefinition definition = null;
		TransactionStatus status = null;
		try {
			definition = new DefaultTransactionDefinition();
			status = this.transactionManager.getTransaction(definition);
			AntecedenteEntity[] items = BaseEntity.fromList(dto);
			for (AntecedenteEntity item : items) {
				this.repositorio.inac(this.dataSource, item);
			}
			this.transactionManager.commit(status);
			resultado.setSuccess(true);
			resultado.setMessage("Se ha registrado correctamente");
		} catch (Exception ex) {
			log.error("guardar", ex);
			resultado.setSuccess(false);
			resultado.setMessage("Ocurrió un error");
			if (this.transactionManager != null) {
				if (status != null)
					this.transactionManager.rollback(status);
			}
		}
		return resultado;
	}

	@Override
	public ResultClassEntity<?> eliminar(EliminarRequest dto) {
		ResultClassEntity resultado = new ResultClassEntity<>();
		resultado.setSuccess(true);
		TransactionDefinition definition = null;
		TransactionStatus status = null;
		try {
			definition = new DefaultTransactionDefinition();
			status = this.transactionManager.getTransaction(definition);
			AntecedenteEntity item = new AntecedenteEntity();
			item.setId(dto.getId());
			item.setIdUsuario(dto.getIdUsuario());
			this.repositorio.eliminar(this.dataSource, item.getId(), item.getIdUsuario(), item.getFechaActual());
			this.transactionManager.commit(status);
			resultado.setSuccess(true);
			resultado.setMessage("Se ha eliminado correctamente");
		} catch (Exception ex) {
			log.error("eliminar", ex);
			resultado.setSuccess(false);
			resultado.setMessage("Ocurrió un error");
			if (this.transactionManager != null) {
				if (status != null)
					this.transactionManager.rollback(status);
			}
		}
		return resultado;
	}

	@Override
	public ResultClassEntity<AntecedenteResponse> encontrarPor(Integer idPlanManejo, String codigo) {
		ResultClassEntity resultado = new ResultClassEntity<>();
		resultado.setSuccess(true);
		try {
			List<AntecedenteEntity> items = this.repositorio.encontrarPor(dataSource, idPlanManejo, codigo);
			List<AntecedenteResponse> dtos = new ArrayList<>();
			if (items.isEmpty() == false) {
				for(AntecedenteEntity item : items) {
					AntecedenteResponse dto = new AntecedenteResponse();
					dto.setId(item.getId());
					dto.getPlanManejo().setId(idPlanManejo);
					dto.setTipo(item.getTipo());
					dto.setCodigo(item.getCodigo());
//					dto.setObservacion(item.getObservacion());
//					dto.setConflicto(item.getConflicto());
//					dto.setPropuestaSolucion(item.getPropuestaSolucion());
					item.getObservaciones().forEach(o->{
						AntecedenteResponse.Observacion dtoObservacion = new AntecedenteResponse.Observacion();
						dtoObservacion.setId(o.getId());
						dtoObservacion.setDescripcion(o.getDescripcion());
						dto.getObservaciones().add(dtoObservacion);
					});
					item.getConflictos().forEach(o->{
						AntecedenteResponse.Conflicto dtoConflicto = new AntecedenteResponse.Conflicto();
						dtoConflicto.setId(o.getId());
						dtoConflicto.setDescripcion(o.getDescripcion());
						dto.getConflictos().add(dtoConflicto);
					});
					item.getPropuestasSoluciones().forEach(o->{
						AntecedenteResponse.PropuestaSolucion dtoPropuestaSol = new AntecedenteResponse.PropuestaSolucion();
						dtoPropuestaSol.setId(o.getId());
						dtoPropuestaSol.setDescripcion(o.getDescripcion());
						dto.getPropuestasSoluciones().add(dtoPropuestaSol);
					});
					dto.setIdUsuario(item.getIdUsuario());
					item.getEspecies().forEach(t->{
						AntecedenteResponse.Especie dtoEspecie = new AntecedenteResponse.Especie();
						dtoEspecie.setId(t.getId());
						dtoEspecie.setNombre(t.getNombre());
						dtoEspecie.setTipo(t.getTipo());
						dto.getEspecies().add(dtoEspecie);
					});
					dtos.add(dto);
				}
			}
			resultado.setSuccess(true);
			resultado.setData(dtos);
			resultado.setMessage("Se ha obtenido correctamente la lista");
		} catch (Exception e) {
			log.error("encontrarPor", e);
			resultado.setSuccess(false);
			resultado.setMessage("Error al listar plan");
		}
		return resultado;
	}

}
