package pe.gob.serfor.mcsniffs.entity.espacial;

import java.util.List;

import lombok.Data;
import lombok.EqualsAndHashCode;
import pe.gob.serfor.mcsniffs.entity.BaseEntity;
@Data
@EqualsAndHashCode(callSuper = false)
public class UbigeoEntity extends BaseEntity {
	Integer id;
	String codigo;
	String nombre;
	UbigeoEntity ubigeo;
}
