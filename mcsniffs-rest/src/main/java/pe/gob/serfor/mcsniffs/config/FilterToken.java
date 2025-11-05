package pe.gob.serfor.mcsniffs.config;

import java.io.IOException;

import javax.servlet.FilterChain;
import javax.servlet.ServletException;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import org.apache.logging.log4j.LogManager;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import com.google.gson.Gson;

import pe.gob.serfor.mcsniffs.entity.SeguridadEntity;
import pe.gob.serfor.mcsniffs.repository.impl.AnexoRepositoryImpl;
import pe.gob.serfor.mcsniffs.service.SeguridadService;

@Component
public class FilterToken extends OncePerRequestFilter {

    // static String auth= null;
    private static final org.apache.logging.log4j.Logger log = LogManager.getLogger(FilterToken.class);

    @Autowired
    private  TokenConfig tokenConfig;

    @Autowired
    private SeguridadService seguridadServicio;


    @Value("${spring.urlSeguridad}")
    private String urlSeguridad;

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
            throws ServletException, IOException {

        String auth = request.getHeader("Authorization");
        //&& auth.startsWith("Bearer")
        if(auth != null ){
            //String jwt = auth.substring(7);
            String jwt = auth;
            String username = tokenConfig.getUsername(jwt);

            if(username != null && SecurityContextHolder.getContext().getAuthentication() == null){
                //UserDetails userDetails = seguridadServicio.UserByUsername(username);
                Gson gson = new Gson();
                SeguridadEntity r = new SeguridadEntity();
                r.setUsername(username);
                UserDetails userDetails = seguridadServicio.servicioLoadUserByUsername(urlSeguridad+"autenticacion/resultUserByUsername", gson.toJson(r), jwt);
                //log.info("doFilterInternal - servicioLoadUserByUsername"+"URLSEGURIDAD :" + urlSeguridad.toString());

                //log.info("doFilterInternal - servicioLoadUserByUsername"+"Response :" + userDetails.toString());
                if(tokenConfig.validateToken(jwt, userDetails)){
                    log.error("doFilterInternal - servicioLoadUserByUsername"+"Response :" + jwt.toString());
                    UsernamePasswordAuthenticationToken authToken = new UsernamePasswordAuthenticationToken(userDetails,null, userDetails.getAuthorities());
                    authToken.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));
                    SecurityContextHolder.getContext().setAuthentication(authToken);
                }
            }
        }
        log.info("doFilterInternal - servicioLoadUserByUsername"+"Response :" + response.toString());
        filterChain.doFilter(request,response);
    }
}
