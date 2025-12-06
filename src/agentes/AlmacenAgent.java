/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package agentes;

import jade.core.Agent;
import jade.core.behaviours.CyclicBehaviour;
import jade.domain.DFService;
import jade.domain.FIPAAgentManagement.DFAgentDescription;
import jade.domain.FIPAAgentManagement.ServiceDescription;
import jade.domain.FIPAException;
import jade.lang.acl.ACLMessage;

import java.util.HashMap;
import java.util.Map;

public class AlmacenAgent extends Agent {
    // Simulación de Base de Datos de productos
    private Map<String, Integer> catalogo;

    protected void setup() {
        System.out.println("Almacén " + getLocalName() + " iniciado.");
        
        // 1. Lógica de Negocio Propia: Inicializar inventario y precios
        catalogo = new HashMap<>();
        catalogo.put("RTX4090", 1500);
        catalogo.put("INTEL-I9", 600);
        catalogo.put("RAM-32GB", 100);

        // 2. Registrar servicio en Páginas Amarillas (DF)
        DFAgentDescription dfd = new DFAgentDescription();
        dfd.setName(getAID());
        ServiceDescription sd = new ServiceDescription();
        sd.setType("venta-hardware");
        sd.setName("JADE-Hardware-Store");
        dfd.addServices(sd);
        try {
            DFService.register(this, dfd);
        } catch (FIPAException fe) {
            fe.printStackTrace();
        }

        // 3. Comportamiento para atender peticiones
        addBehaviour(new CyclicBehaviour(this) {
            public void action() {
                ACLMessage msg = receive();
                if (msg != null) {
                    // Procesar mensaje
                    String productoSolicitado = msg.getContent();
                    System.out.println("Almacén: Recibida solicitud de stock para: " + productoSolicitado);
                    
                    ACLMessage reply = msg.createReply();
                    
                    // Lógica de validación de stock
                    if (catalogo.containsKey(productoSolicitado)) {
                        int precio = catalogo.get(productoSolicitado);
                        reply.setPerformative(ACLMessage.INFORM);
                        reply.setContent(String.valueOf(precio));
                        System.out.println("Almacén: Precio enviado (" + precio + ")");
                    } else {
                        reply.setPerformative(ACLMessage.FAILURE);
                        reply.setContent("No disponible");
                    }
                    send(reply);
                } else {
                    block();
                }
            }
        });
    }
}