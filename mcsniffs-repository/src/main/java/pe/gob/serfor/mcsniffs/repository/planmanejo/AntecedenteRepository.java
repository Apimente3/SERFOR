package pe.gob.serfor.mcsniffs.repository.planmanejo;

import java.time.LocalDate;
import java.util.Date;
import java.util.List;

import javax.sql.DataSource;

import pe.gob.serfor.mcsniffs.entity.DMLEntity;
import pe.gob.serfor.mcsniffs.entity.planmanejo.AntecedenteEntity;

public interface AntecedenteRepository {
	DMLEntity inac(DataSource ds, AntecedenteEntity item)  throws Exception;
	DMLEntity eliminar(DataSource ds, Integer id, Integer idUsuario, LocalDate fechaActual)  throws Exception;
	List<AntecedenteEntity> encontrarPor(DataSource ds, Integer idPlanManejo, String codigo)  throws Exception;
}
