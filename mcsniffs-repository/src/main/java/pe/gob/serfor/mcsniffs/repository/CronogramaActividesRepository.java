package pe.gob.serfor.mcsniffs.repository;

import java.util.List;
import org.springframework.stereotype.Repository;

import pe.gob.serfor.mcsniffs.entity.CronogramaActividesEntity;
import pe.gob.serfor.mcsniffs.entity.Dto.CronogramaActividad.CronogramaActividadDto;
import pe.gob.serfor.mcsniffs.entity.ResultClassEntity;
import pe.gob.serfor.mcsniffs.entity.CronogramaActividadDetalleEntity;
import pe.gob.serfor.mcsniffs.entity.CronogramaActividadEntity;
import pe.gob.serfor.mcsniffs.entity.ResultEntity;

public interface CronogramaActividesRepository {

    ResultEntity<CronogramaActividesEntity> listarCronogramaActividades(CronogramaActividesEntity request);
    ResultEntity<CronogramaActividadEntity> eliminarCronogramaActividades(CronogramaActividadEntity request);

    /***Métodos para el manejo de Cronograma Actividades usando tabla detalle*******/
    ResultEntity<CronogramaActividadEntity> registrarCronogramaActividad(CronogramaActividadEntity request);
    ResultEntity<CronogramaActividadEntity> EliminarCronogramaActividad(CronogramaActividadEntity request);
    ResultEntity<CronogramaActividadEntity> listarCronogramaActividad(CronogramaActividadEntity request);
    ResultEntity<CronogramaActividadEntity> ListarCronogramaActividadTitular(CronogramaActividadEntity request);
    
    ResultEntity<CronogramaActividadEntity> registrarMarcaCronogramaActividadDetalle(CronogramaActividadDetalleEntity request);
    /** 
    ResultEntity<CronogramaActividesEntity> ListarCronogramaActividadDetalle(CronogramaActividesEntity request);
    **/
    //JaquelineDB
    ResultClassEntity EliminarCronogramaActividadDetalle(CronogramaActividadEntity filtro);
    ResultClassEntity RegistrarConfiguracionCronogramaActividad(CronogramaActividadDto request);
    ResultClassEntity ListarPorFiltroCronogramaActividad(CronogramaActividadDto request);

}
