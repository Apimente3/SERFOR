package pe.gob.serfor.mcsniffs.dto.planmanejo;

import java.util.Hashtable;
import java.util.List;

import com.fasterxml.jackson.annotation.JsonAlias;
import com.fasterxml.jackson.annotation.JsonProperty;

import lombok.Data;
import pe.gob.serfor.mcsniffs.dto.BaseDTO;
import pe.gob.serfor.mcsniffs.entity.tipo.PropertyMap;

@Data
public class PropiedadRequest extends BaseDTO {
	Integer id;
	Integer idPlanManejo;
	@JsonProperty("properties")
	@JsonAlias("propiedades")
	PropertyMap<String, Object> propiedades;
	Integer idUsuario;

}
