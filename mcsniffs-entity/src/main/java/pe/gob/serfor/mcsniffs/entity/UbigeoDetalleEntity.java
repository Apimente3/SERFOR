package pe.gob.serfor.mcsniffs.entity;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class UbigeoDetalleEntity {
    String codUbigeo;
    String nomDepartamento;
    String nomProvincia;
    String nomDistrito;
}
