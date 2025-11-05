package pe.gob.serfor.mcsniffs.config;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.annotation.authentication.builders.AuthenticationManagerBuilder;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.builders.WebSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configuration.WebSecurityConfigurerAdapter;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.password.NoOpPasswordEncoder;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import pe.gob.serfor.mcsniffs.service.impl.SeguridadServiceImpl;


@EnableWebSecurity
public class SecurityConfiguration extends WebSecurityConfigurerAdapter {
    @Autowired
    private SeguridadServiceImpl serv;
    @Autowired
    private FilterToken jwt;

    @Override
    protected void configure(AuthenticationManagerBuilder auth) throws Exception {
        auth.userDetailsService(serv).passwordEncoder(NoOpPasswordEncoder.getInstance());
    }

    @Override
    protected void configure(HttpSecurity http) throws Exception {
        //super.configure(http);

        http
                // ...
                .headers()
                .xssProtection()
                .and()
                .contentSecurityPolicy("style-src 'self' somecdn.css.com; script-src 'self'; form-action 'self'")
                .and()
                .cacheControl()
                .and()
                .frameOptions().sameOrigin()
                .httpStrictTransportSecurity().disable();

        http.cors();
        http.csrf().disable().authorizeRequests().antMatchers("/**/token"
                , "/**/login"
                , "/**/recuperarClave/*"
                , "/**/RegistrarSolicitudAcceso"
                , "/**/ListarPorCodigoParametroValor"
                , "/**/ListarPorFiltroDepartamento"
                , "/**/listarPorFilroProvincia"
                , "/**/listarPorFilroDistrito"
                , "/**/cargarArchivo"
                , "/**/ListarPorFiltroAutoridadForestal"
                , "/**/listarEspecieNombre"
                , "/**/listarTipoBosque"
                , "/**/cargarArchivoGeneralCod"
                , "/**/DescargarArchivoGeneral"
                , "/**/DescargarArchivoGeneralCod"
                , "/**/listaProcesoOferta"
                , "/**/listaUnidadOfertable"
                ,"/**/listarParametroPorPrefijo"
                ,"/**/registrarProcesoOferta"
                ,"/**/actualizarEstadoProcesoOferta"
                ,"/**/eliminarArchivo"
        ).permitAll()
                .anyRequest().authenticated().and()
                .sessionManagement().sessionCreationPolicy(SessionCreationPolicy.STATELESS);
        http.addFilterBefore(jwt, UsernamePasswordAuthenticationFilter.class);
    }

    @Override
    @Bean
    public AuthenticationManager authenticationManagerBean() throws Exception {
        return super.authenticationManagerBean();
    }

    @Override
    public void configure(WebSecurity web) throws Exception {
        web.ignoring().antMatchers("/v2/api-docs/**");
        web.ignoring().antMatchers("/swagger.json");
        web.ignoring().antMatchers("/swagger-ui.html");
        web.ignoring().antMatchers("/swagger-resources/**");
        web.ignoring().antMatchers("/webjars/**");
    }
}
