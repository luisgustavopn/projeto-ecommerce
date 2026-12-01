package br.com.ecommerce;

import br.com.ecommerce.service.ServiceContainer;
import br.com.ecommerce.util.Inicializador;
import br.com.ecommerce.view.MenuPrincipal;

public class Main {
    public static void main(String[] args) {
        ServiceContainer services = new ServiceContainer();
        Inicializador.before(services.getUsuarioService());

        MenuPrincipal menu = new MenuPrincipal(services);
        menu.iniciar();
    }
}
