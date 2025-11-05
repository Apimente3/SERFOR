package pe.gob.serfor.mcsniffs.service.planmanejo.impl;

import java.util.ArrayList;
import java.util.List;

import org.apache.logging.log4j.LogManager;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.TransactionDefinition;
import org.springframework.transaction.TransactionStatus;
import org.springframework.transaction.support.DefaultTransactionDefinition;

import pe.gob.serfor.mcsniffs.dto.espacial.FeatureResponse;
import pe.gob.serfor.mcsniffs.dto.planmanejo.AntecedenteResponse;
import pe.gob.serfor.mcsniffs.dto.planmanejo.EliminarRequest;
import pe.gob.serfor.mcsniffs.dto.planmanejo.InfraestructuraRequest;
import pe.gob.serfor.mcsniffs.dto.planmanejo.InfraestructuraResponse;
import pe.gob.serfor.mcsniffs.entity.BaseEntity;
import pe.gob.serfor.mcsniffs.entity.ResultClassEntity;
import pe.gob.serfor.mcsniffs.entity.planmanejo.AntecedenteEntity;
import pe.gob.serfor.mcsniffs.entity.planmanejo.InfraestructuraEntity;
import pe.gob.serfor.mcsniffs.repository.planmanejo.InfraestructuraRepository;
import pe.gob.serfor.mcsniffs.service.impl.BaseService;
import pe.gob.serfor.mcsniffs.service.planmanejo.InfraestructuraService;

@Service
public class InfraestructuraServiceImpl extends BaseService implements InfraestructuraService {
	private static final org.apache.logging.log4j.Logger log = LogManager.getLogger(InfraestructuraService.class);
	@Autowired
	private InfraestructuraRepository repositorio;

	@Override
	public ResultClassEntity<?> guardar(List<InfraestructuraRequest> dto) {
		ResultClassEntity resultado = new ResultClassEntity<>();
		resultado.setSuccess(true);
		TransactionDefinition definition = null;
		TransactionStatus status = null;
		try {
			definition = new DefaultTransactionDefinition();
			status = this.transactionManager.getTransaction(definition);
			InfraestructuraEntity[] items = BaseEntity.fromList(dto);
			int i = 0;
			for(InfraestructuraEntity item: items) {
				item.setGeometria(dto.get(i).getFeature().getGeometry());
				item.setPropiedades(dto.get(i).getFeature().getProperties());
				i++;
			}
			
			for (InfraestructuraEntity item : items) {
				item.getGeometria().setSRID(item.getSridOriginal());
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
			InfraestructuraEntity item = new InfraestructuraEntity();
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
	public ResultClassEntity<InfraestructuraResponse> encontrarPor(Integer idPlanManejo, String codigo) {
		ResultClassEntity resultado = new ResultClassEntity<>();
		resultado.setSuccess(true);
		try {
			List<InfraestructuraEntity> items = this.repositorio.encontrarPor(dataSource, idPlanManejo, codigo);
			List<InfraestructuraResponse> dtos = new ArrayList<>();
			if (items.isEmpty() == false) {
				for(InfraestructuraEntity item : items) {
					InfraestructuraResponse dto = new InfraestructuraResponse();
					dto.setId(item.getId());
					dto.getPlanManejo().setId(idPlanManejo);
					dto.setCodigo(item.getCodigo());
					dto.setTipo(item.getTipo());
					dto.setNombre(item.getNombre());
					dto.setObservacion(item.getObservacion());
					dto.setSridOriginal(item.getSridOriginal());
					dto.setArea(item.getArea());
					dto.setSeleccionado(item.getSeleccionado());
					dto.setFeature(new FeatureResponse());
					dto.getFeature().setGeometry(item.getGeometria());
					dto.getFeature().setProperties(item.getPropiedades());
					dtos.add(dto);
				}
			}
			resultado.setSuccess(true);
			resultado.setData(dtos);
			resultado.setMessage("Se ha obtenido correctamente la lista");
		} catch (Exception e) {
			log.error("encontrarPor", e);
			resultado.setSuccess(false);
			resultado.setMessage("Error al listar");
		}
		return resultado;
	}

}
