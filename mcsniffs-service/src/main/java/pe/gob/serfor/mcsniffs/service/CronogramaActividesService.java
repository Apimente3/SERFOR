package pe.gob.serfor.mcsniffs.service;

import java.util.List;

import org.springframework.web.multipart.MultipartFile;
import pe.gob.serfor.mcsniffs.entity.CronogramaActividadEntity;
import pe.gob.serfor.mcsniffs.entity.CronogramaActividesEntity;
import pe.gob.serfor.mcsniffs.entity.Dto.CronogramaActividad.CronogramaActividadDto;
import pe.gob.serfor.mcsniffs.entity.ResultClassEntity;
import pe.gob.serfor.mcsniffs.entity.ResultEntity;

public interface CronogramaActividesService {
    
    ResultEntity<CronogramaActividesEntity> listarCronogramaActividades(CronogramaActividesEntity request);
    ResultEntity<CronogramaActividadEntity> registrarCronogramaActividades(List<CronogramaActividadEntity> request);
    ResultEntity<CronogramaActividesEntity> eliminarCronogramaActividades(CronogramaActividesEntity request);

    List<Object[]> ListarCronogramaActividadesPivot(CronogramaActividesEntity request);

    /***Métodos para el manejo de Cronograma Actividades usando tabla detalle*******/
    ResultEntity<CronogramaActividadEntity> registrarCronogramaActividad(CronogramaActividadEntity request);
    ResultEntity<CronogramaActividadEntity> eliminarCronogramaActividad(CronogramaActividadEntity request);
    ResultEntity<CronogramaActividadEntity> listarCronogramaActividad(CronogramaActividadEntity request);
    ResultEntity<CronogramaActividadEntity> ListarCronogramaActividadTitular(CronogramaActividadEntity request);
    ResultEntity<CronogramaActividadEntity> RegistrarMarcaCronogramaActividadDetalle(CronogramaActividadEntity request);
    ResultEntity<CronogramaActividesEntity> ListarCronogramaActividadDetalle(CronogramaActividesEntity request);
//JaquelineDB
    ResultClassEntity EliminarCronogramaActividadDetalle(CronogramaActividadEntity filtro);

    ResultClassEntity registrarCronogramaActividadExcel(MultipartFile file, String nombreHoja, int numeroFila, int numeroColumna, String codigoProceso, String codigoActividad, int idPlanManejo, int idUsuarioRegistro, String token) throws Exception;
    ResultClassEntity RegistrarConfiguracionCronogramaActividad(CronogramaActividadDto request);
    ResultClassEntity ListarPorFiltroCronogramaActividad(CronogramaActividadDto request);
}
