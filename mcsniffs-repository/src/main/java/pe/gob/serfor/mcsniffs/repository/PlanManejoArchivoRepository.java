package pe.gob.serfor.mcsniffs.repository;

import pe.gob.serfor.mcsniffs.entity.PlanManejoArchivo;
import pe.gob.serfor.mcsniffs.entity.PlanManejoArchivoInput;
import pe.gob.serfor.mcsniffs.entity.ResultClassEntity;

public interface PlanManejoArchivoRepository {

    ResultClassEntity<PlanManejoArchivo> listarPlanManejoArchivo(PlanManejoArchivoInput obj); 
    
    

}
