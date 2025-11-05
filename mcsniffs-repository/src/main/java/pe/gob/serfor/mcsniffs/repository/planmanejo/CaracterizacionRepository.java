package pe.gob.serfor.mcsniffs.repository.planmanejo;

import java.time.LocalDate;
import java.util.Date;
import java.util.List;

import javax.sql.DataSource;

import pe.gob.serfor.mcsniffs.entity.DMLEntity;
import pe.gob.serfor.mcsniffs.entity.planmanejo.CaracterizacionEntity;

public interface CaracterizacionRepository {
	DMLEntity inac(DataSource ds, CaracterizacionEntity item)  throws Exception;
	DMLEntity eliminar(DataSource ds, Integer id, Integer idUsuario, LocalDate fechaActual)  throws Exception;
	List<CaracterizacionEntity> encontrarPor(DataSource ds, Integer idPlanManejo, String codigo)  throws Exception;
}
