package br.com.ecommerce;

import br.com.ecommerce.service.UsuarioService;
import br.com.ecommerce.view.MenuPrincipal;

public class Main {
    public static void main(String[] args) {
        UsuarioService authService = new UsuarioService();
        //DataSeeder.inicializar(authService); Exemplo chamando o job que o Wermesson vai criar na mesma instância de authService
        MenuPrincipal menu = new MenuPrincipal(authService);
        menu.iniciar();
    }
}