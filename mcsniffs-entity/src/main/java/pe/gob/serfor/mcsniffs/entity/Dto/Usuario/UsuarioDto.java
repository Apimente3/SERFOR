package pe.gob.serfor.mcsniffs.entity.Dto.Usuario;

import lombok.Data;
import pe.gob.serfor.mcsniffs.entity.AuditoriaEntity;

import java.io.Serializable;
import java.util.Date;
@Data
public class UsuarioDto   implements Serializable {
   Integer idusuario;
   String  region;
   Integer idPerfil;
   String  perfil;
   String codigoAplicacion;
   String CodigoUsuario;
   String CodigoEmpleado;
   String Contraseña;
   String Usuario;
   String Estado;
   String NumeroDocumento;
   String CorreoElectronico;
   Integer IDTipoDocumento;
   Integer IDEntidad;
   Integer IDEmpresa;
   String Nombres;
   String ApellidoPaterno;
   String ApellidoMaterno;
   Integer IDAutoridad;
   Integer idUsuarioFiltrar;
   String ubigeos;
   String codigoPerfil;
}
