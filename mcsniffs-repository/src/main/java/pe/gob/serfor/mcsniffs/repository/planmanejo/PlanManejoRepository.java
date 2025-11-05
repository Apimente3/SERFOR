package pe.gob.serfor.mcsniffs.repository.planmanejo;

import java.util.List;

import javax.sql.DataSource;

import pe.gob.serfor.mcsniffs.entity.titulohabilitante.TituloHabilitanteEntity;

public interface PlanManejoRepository {
	List<TituloHabilitanteEntity>encontrarTituloHabilitantes(DataSource ds, Integer id) throws Exception;
}
