/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package agentes;

import jade.core.Agent;
import jade.core.AID;
import jade.core.behaviours.CyclicBehaviour;
import jade.core.behaviours.OneShotBehaviour;
import jade.domain.DFService;
import jade.domain.FIPAAgentManagement.DFAgentDescription;
import jade.domain.FIPAAgentManagement.ServiceDescription;
import jade.domain.FIPAException;
import jade.lang.acl.ACLMessage;

public class TecnicoAgent extends Agent {

    protected void setup() {
        System.out.println("Técnico " + getLocalName() + " listo para trabajar.");

        // Escucha peticiones de clientes
        addBehaviour(new CyclicBehaviour(this) {
            public void action() {
                ACLMessage msg = receive();
                
                // Solo atiende mensajes REQUEST de clientes
                if (msg != null && msg.getPerformative() == ACLMessage.REQUEST) {
                    String tipoPC = msg.getContent();
                    System.out.println("Técnico: El cliente quiere una PC tipo: " + tipoPC);

                    // Lógica de Negocio: Traducir "Tipo de PC" a "Componente Clave"
                    String componenteNecesario = "";
                    if(tipoPC.equalsIgnoreCase("Gamer")) componenteNecesario = "RTX4090";
                    else if(tipoPC.equalsIgnoreCase("Oficina")) componenteNecesario = "RAM-32GB";
                    
                    // Iniciar búsqueda de proveedor
                    buscarYCotizar(msg.getSender(), componenteNecesario);
                } else {
                    block();
                }
            }
        });
    }

    private void buscarYCotizar(AID clienteAID, String componente) {
        addBehaviour(new OneShotBehaviour() {
            public void action() {
                // 1. Buscar en Páginas Amarillas
                DFAgentDescription template = new DFAgentDescription();
                ServiceDescription sd = new ServiceDescription();
                sd.setType("venta-hardware");
                template.addServices(sd);

                try {
                    DFAgentDescription[] result = DFService.search(myAgent, template);
                    if (result.length > 0) {
                        AID proveedor = result[0].getName(); // Tomamos el primer proveedor encontrado
                        
                        // 2. Enviar mensaje al Almacén
                        ACLMessage requestToStore = new ACLMessage(ACLMessage.REQUEST);
                        requestToStore.addReceiver(proveedor);
                        requestToStore.setContent(componente);
                        send(requestToStore);
                        System.out.println("Técnico: Preguntando precio de " + componente + " al agente " + proveedor.getLocalName());

                        // 3. Esperar respuesta (Bloqueante simple para demostración)
                        ACLMessage reply = blockingReceive();
                        if (reply != null && reply.getPerformative() == ACLMessage.INFORM) {
                            int precioCosto = Integer.parseInt(reply.getContent());
                            
                            // Lógica de Negocio: Calcular precio final (Costo + 20% Mano de obra + Impuestos)
                            double precioFinal = (precioCosto * 1.20) + 50; 
                            
                            // 4. Responder al Cliente Original
                            ACLMessage proposal = new ACLMessage(ACLMessage.PROPOSE);
                            proposal.addReceiver(clienteAID);
                            proposal.setContent("Presupuesto para tu PC " + componente + ": $" + precioFinal);
                            send(proposal);
                        }
                    }
                } catch (FIPAException e) {
                    e.printStackTrace();
                }
            }
        });
    }
}
