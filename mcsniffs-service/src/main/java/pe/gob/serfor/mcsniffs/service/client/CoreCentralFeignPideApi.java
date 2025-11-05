package pe.gob.serfor.mcsniffs.service.client;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestParam;


import pe.gob.serfor.mcsniffs.entity.Dto.CoreCentral.CuencaDto;
import pe.gob.serfor.mcsniffs.entity.Dto.CoreCentral.CuencaSubCuencaDto;
import pe.gob.serfor.mcsniffs.entity.Dto.CoreCentral.EspecieForestalDto;
import pe.gob.serfor.mcsniffs.entity.Dto.CoreCentral.ProductoDto;
import pe.gob.serfor.mcsniffs.entity.Parametro.EspecieFloresRequestDto;
import pe.gob.serfor.mcsniffs.entity.Parametro.PlanManejoDto;


 @FeignClient(name = "coreCentral" ,url = "${spring.urlMcsniffsCoreCentral}") 
// @FeignClient(name = "coreCentral" ,url = "https://apidev.serfor.gob.pe:8243/corecentral-rest/1.0/api/")
public interface CoreCentralFeignPideApi {    

    @GetMapping("coreCentral/listarComboCuenca")
    CuencaDto listarComboCuenca(@RequestHeader(value = "Authorization", required = true) String authorizationHeader);

    @GetMapping("coreCentral/listarCuencaSubcuenca")
    CuencaSubCuencaDto listarCuencaSubcuenca(@RequestHeader(value = "Authorization", required = true) String authorizationHeader);

    
    @PostMapping("coreCentral/listarPorFiltroTipoProducto")
    ProductoDto listarPorFiltroTipoProducto(@RequestHeader(value = "Authorization", required = true) String authorizationHeader,
    @RequestBody PlanManejoDto param);

    @PostMapping("coreCentral/listaPorFiltroEspecieForestalCites")
    EspecieForestalDto listaPorFiltroEspecieForestalCites(@RequestHeader(value = "Authorization", required = true) String authorizationHeader,
    @RequestBody EspecieFloresRequestDto IdsEspecie);

    

}
