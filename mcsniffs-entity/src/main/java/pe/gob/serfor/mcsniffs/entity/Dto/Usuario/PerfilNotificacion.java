package pe.gob.serfor.mcsniffs.entity.Dto.Usuario;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import pe.gob.serfor.mcsniffs.entity.AuditoriaEntity;

import java.io.Serializable;
import java.util.Date;
@Data
@AllArgsConstructor
@NoArgsConstructor
public class PerfilNotificacion  implements Serializable  {
    String codigoPerfil;
    String codigoAplicacion;


}
