package pe.gob.serfor.mcsniffs.repository;

import java.util.List;

import pe.gob.serfor.mcsniffs.entity.*;

public interface ActividadAprovechamientoRepository {
    ResultEntity<ActividadAprovechamientoEntity> ListarActvidadAprovechamiento(ActividadAprovechamientoParam request) throws Exception;
    ResultClassEntity RegistrarActvidadAprovechamiento(List<ActividadAprovechamientoEntity>  request) throws Exception;
    ResultClassEntity EliminarActvidadAprovechamiento(ActividadAprovechamientoParam request) throws Exception;
    ResultClassEntity EliminarActvidadAprovechamientoDet(ActividadAprovechamientoParam request) throws Exception;
    ResultClassEntity EliminarActvidadAprovechamientoDetSub(ActividadAprovechamientoParam request) throws Exception;
    ResultClassEntity RegistrarActvidadAprovechamientoEspecie(List<ActividadAprovechamientoEspecieEntity>  request) throws Exception;
    ResultClassEntity RegistrarActvidadAprovechamientoArea(List<ActividadAprovechamientoParam>  request) throws Exception;
    ResultClassEntity EliminarActvidadAprovechamientoArea(ActividadAprovechamientoParam  request) throws Exception;

}
