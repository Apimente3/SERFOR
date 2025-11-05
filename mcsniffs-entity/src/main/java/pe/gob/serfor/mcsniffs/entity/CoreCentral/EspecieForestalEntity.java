package pe.gob.serfor.mcsniffs.entity.CoreCentral;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import pe.gob.serfor.mcsniffs.entity.AuditoriaEntity;

import java.io.Serializable;
import java.math.BigDecimal;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class EspecieForestalEntity extends AuditoriaEntity implements Serializable {

    short idEspecie ;
    String codfor ;
    String nombreCientifico ;
    String nombreComun ;
    String autor ;
    String sinonimia ;
    String familia ;
	Integer numero_lista ;
	String fuente;
	String categoria ;
	String oficial ;
	String habitoCrecimiento ;
	String tipouso ;
	String cites;
	String nombrecomercial;
	Integer dmc ;
	Integer idFuenteOficial;
	Integer cantidad;
	Short idFamilia ;
	
	Integer idCategoriaEstado;
	String descripcionCategoria;
	String codigoCategoria;
	BigDecimal valorVENCategoria;
	Short idNombreComun;
	String especie;
	String esMaderable;
	String nombreGeneradoExtension;
	byte[] bytesEjemplo;
	
}
