package br.com.ecommerce;

import br.com.ecommerce.service.UsuarioService;
import br.com.ecommerce.util.Inicializador;
import br.com.ecommerce.view.MenuPrincipal;

public class Main {
    public static void main(String[] args) {
    	
    	Inicializador.before();
    	
        UsuarioService authService = new UsuarioService();
        MenuPrincipal menu = new MenuPrincipal(authService);
        menu.iniciar();
    }
}