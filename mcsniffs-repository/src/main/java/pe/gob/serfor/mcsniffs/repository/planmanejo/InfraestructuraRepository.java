package pe.gob.serfor.mcsniffs.repository.planmanejo;

import java.time.LocalDate;
import java.util.Date;
import java.util.List;

import javax.sql.DataSource;

import pe.gob.serfor.mcsniffs.entity.DMLEntity;
import pe.gob.serfor.mcsniffs.entity.planmanejo.InfraestructuraEntity;

public interface InfraestructuraRepository {
	DMLEntity inac(DataSource ds, InfraestructuraEntity item)  throws Exception;
	DMLEntity eliminar(DataSource ds, Integer id, Integer idUsuario, LocalDate fechaActual)  throws Exception;
	List<InfraestructuraEntity> encontrarPor(DataSource ds, Integer idPlanManejo, String codigo)  throws Exception;
}
