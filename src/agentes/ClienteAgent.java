/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package agentes;

import jade.core.Agent;
import jade.core.AID;
import jade.core.behaviours.TickerBehaviour;
import jade.lang.acl.ACLMessage;

public class ClienteAgent extends Agent {

    protected void setup() {
        System.out.println("Cliente " + getLocalName() + " entrando a la tienda.");

        // Espera 5 segundos antes de pedir para dar tiempo a que los otros agentes arranquen
        addBehaviour(new TickerBehaviour(this, 5000) {
            boolean pedidoRealizado = false;

            protected void onTick() {
                if (!pedidoRealizado) {
                    System.out.println("Cliente: ¡Hola! Quiero armar una computadora.");
                    
                    // Envia mensaje al Técnico (Asumimos que conocemos su nombre local 'tecnico')
                    ACLMessage msg = new ACLMessage(ACLMessage.REQUEST);
                    msg.addReceiver(new AID("tecnico", AID.ISLOCALNAME));
                    msg.setContent("Gamer"); // Lógica: El cliente decide qué quiere
                    send(msg);
                    
                    pedidoRealizado = true;
                } else {
                    // Escuchar respuesta del técnico
                    ACLMessage reply = myAgent.receive();
                    if (reply != null) {
                        System.out.println("Cliente: Respuesta recibida -> " + reply.getContent());
                        // Terminar agente tras recibir respuesta
                        myAgent.doDelete(); 
                    }
                }
            }
        });
    }
}