package pe.gob.serfor.mcsniffs.repository.proteccionUmf;

import pe.gob.serfor.mcsniffs.entity.DMLEntity;
import pe.gob.serfor.mcsniffs.entity.ProteccionUmfEntity;
import pe.gob.serfor.mcsniffs.entity.planmanejo.InfraestructuraEntity;
import pe.gob.serfor.mcsniffs.entity.titulohabilitante.TituloHabilitanteEntity;

import javax.sql.DataSource;
import java.util.List;

public interface ProteccionUmfRepository {

    DMLEntity insertarProteccionUfm(DataSource ds, List<ProteccionUmfEntity> item)  throws Exception;

    DMLEntity updateProteccionUfm(DataSource ds, ProteccionUmfEntity item)  throws Exception;

    List<ProteccionUmfEntity> listarProteccionUfm(DataSource ds, Integer id) throws Exception;

}
