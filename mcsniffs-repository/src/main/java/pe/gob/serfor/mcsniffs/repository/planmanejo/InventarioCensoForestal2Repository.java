package pe.gob.serfor.mcsniffs.repository.planmanejo;

import pe.gob.serfor.mcsniffs.dto.planmanejo.InventarioCensoForestalInvRptResponse;
import pe.gob.serfor.mcsniffs.dto.planmanejo.InventarioCensoForestalRptResponse;

import javax.sql.DataSource;
import java.util.List;

public interface InventarioCensoForestal2Repository {

    List<InventarioCensoForestalRptResponse> listarcensoinventarioresultado(DataSource ds, Integer id_plan_manejo) throws Exception;

	List<InventarioCensoForestalRptResponse> listarcensoinventarioresumen(DataSource ds, Integer id_plan_manejo) throws Exception;

    List<InventarioCensoForestalInvRptResponse> listarcensoinventarioespecie(DataSource ds, Integer id_plan_manejo) throws Exception;
}
