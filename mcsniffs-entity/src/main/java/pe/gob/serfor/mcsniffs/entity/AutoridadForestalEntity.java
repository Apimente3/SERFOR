package pe.gob.serfor.mcsniffs.entity;


import lombok.Data;

@Data
public class AutoridadForestalEntity extends AuditoriaEntity {
    Integer idAutoridadForestal;
    String nombre;
    String codigo;
    String direccion;
    String telefono;
    String responsable;
    String  codUbigeo;
    Integer zonaUTM;
    Integer idOrigen;
    Integer idTipoAutoridad;
    String fuente;
    String documentoRegistro;


}
