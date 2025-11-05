package pe.gob.serfor.mcsniffs.service.planmanejo.impl;

import java.util.ArrayList;
import java.util.List;

import javax.sql.DataSource;

import org.apache.logging.log4j.LogManager;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.TransactionDefinition;
import org.springframework.transaction.TransactionStatus;
import org.springframework.transaction.support.DefaultTransactionDefinition;

import pe.gob.serfor.mcsniffs.dto.planmanejo.AntecedenteRequest;
import pe.gob.serfor.mcsniffs.dto.planmanejo.AntecedenteResponse;
import pe.gob.serfor.mcsniffs.dto.planmanejo.CaracterizacionRequest;
import pe.gob.serfor.mcsniffs.dto.planmanejo.CaracterizacionResponse;
import pe.gob.serfor.mcsniffs.dto.planmanejo.EliminarRequest;
import pe.gob.serfor.mcsniffs.entity.BaseEntity;
import pe.gob.serfor.mcsniffs.entity.DMLEntity;
import pe.gob.serfor.mcsniffs.entity.ResultClassEntity;
import pe.gob.serfor.mcsniffs.entity.planmanejo.AntecedenteEntity;
import pe.gob.serfor.mcsniffs.entity.planmanejo.CaracterizacionEntity;
import pe.gob.serfor.mcsniffs.entity.planmanejo.InfraestructuraEntity;
import pe.gob.serfor.mcsniffs.repository.planmanejo.CaracterizacionRepository;
import pe.gob.serfor.mcsniffs.service.impl.BaseService;
import pe.gob.serfor.mcsniffs.service.planmanejo.CaracterizacionService;

@Service
public class CaracterizacionServiceImpl extends BaseService implements CaracterizacionService {
	private static final org.apache.logging.log4j.Logger log = LogManager.getLogger(CaracterizacionService.class);
	@Autowired
	private CaracterizacionRepository repositorio;

	@Override
	public ResultClassEntity<?> guardar(List<CaracterizacionRequest> dto) {
		ResultClassEntity resultado = new ResultClassEntity<>();
		resultado.setSuccess(true);
		TransactionDefinition definition = null;
		TransactionStatus status = null;
		try {
			definition = new DefaultTransactionDefinition();
			status = this.transactionManager.getTransaction(definition);
			CaracterizacionEntity[] items = BaseEntity.fromList(dto);
			for (CaracterizacionEntity item : items) {
				this.inac(this.dataSource, item);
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

	private DMLEntity inac(DataSource ds, CaracterizacionEntity item) throws Exception {
		if(item.getPadre()==null) {
			item.setPadre(new CaracterizacionEntity());
			item.getPadre().setId(0);
		}
		Integer id =0;
		if(id.equals(item.getPadre().getId()))
			item.getPadre().setId(null);
		if(item.getSeleccionado()== null)
			item.setSeleccionado(false);
		DMLEntity itemDml = this.repositorio.inac(this.dataSource, item);
		if (itemDml.getSuccess() == false)
			throw new Exception("No se pudo registrar");
		if (item.getHijos() != null && item.getHijos().isEmpty() == false) {
			for(CaracterizacionEntity t : item.getHijos()) {
				t.setPadre(new CaracterizacionEntity());
				t.getPadre().setId(itemDml.getId());
				this.inac(ds, t);
			}
			
		}
		return itemDml;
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
			CaracterizacionEntity item = new CaracterizacionEntity();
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
	public ResultClassEntity<CaracterizacionResponse> encontrarPor(Integer idPlanManejo, String codigo) {
		ResultClassEntity resultado = new ResultClassEntity<>();
		resultado.setSuccess(true);
		try {
			List<CaracterizacionEntity> items = this.repositorio.encontrarPor(dataSource, idPlanManejo, codigo);
			List<CaracterizacionResponse> dtos = new ArrayList<>();
			if (items.isEmpty() == false) {
				for(CaracterizacionEntity item: items) {
					CaracterizacionResponse dto = new CaracterizacionResponse();
					dto.setId(item.getId());
					dto.getPlanManejo().setId(idPlanManejo);
					dto.setCodigo(item.getCodigo());
					dto.setNombre(item.getNombre());
					dto.setSeleccionado(item.getSeleccionado());
					dto.setDetalle(item.getDetalle());
					dto.setPadre(new CaracterizacionResponse());
					dto.getPadre().setId(item.getPadre().getId());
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