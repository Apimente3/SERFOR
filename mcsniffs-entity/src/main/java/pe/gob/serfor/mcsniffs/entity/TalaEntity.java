package pe.gob.serfor.mcsniffs.entity;

import java.io.Serializable;
import java.util.Date;


import lombok.Data;

@Data
public class TalaEntity  extends AuditoriaEntity implements Serializable {
    private int idTala;
    private	int IdTalaDesktop;
    private	int idCensoForestalDetalle;
    private	Date fechaTala;
    private	int cantidadRama;
    private	String Observaciones;
    private	int accionEstado;
    private int accionEstadoTrozado;
    private int cambioEstado;
    private	int numeroTrozado;
    private	Date fechaTrozado;
    private	String observacionTrozado;
    private int idSincronizacion;;
    
}
