import java.util.Scanner;
import java.util.Random;

import javax.swing.Timer;
import java.awt.event.ActionListener;
import java.awt.event.ActionEvent;

public class Main
{
    //Liste für alle Flugzeuge
    private List<Flugzeug> traffic;
    
    private FlugzeugGUI gui;
    private TauMonitorGUI tauMonitor;
    public Main(){
        //Liste instanziieren
        traffic = new List<Flugzeug>();
        Scanner sc = new Scanner(System.in);
        
        //mein Flugzeug erstellen
        neuesFlugzeug(true, true, true, true, 5000);//Ich da übergabewert Boolean binIch = true
        //Da das Flugzeug das hinzugefügt wurde das letzte ist reicht toLast um das richtige Objekt zu treffen
        traffic.toLast();
        Flugzeug ich = traffic.getContent();
        //Koordinaten setzen
        ich.setX(0); //m im Westen
        ich.setY(0); //m nach Süden
        ich.setZ(traffic.getContent().gibFH());
        //Geschwindigkeitsvektoren festlegen
        ich.setVelocity(100, 50, 10); //m/s nach Osten/Westen, m/s nach Norden/Süden, 50m/s nach Oben/Unten
        
        // Erstelle zwei Testflugzeuge
        neuesFlugzeug(true, true, false, true, 5500); //Fremdes Flugzeug 1
        traffic.toLast();
        Flugzeug gegner1 = traffic.getContent();
        gegner1.setX(4000);
        gegner1.setY(2000);
        gegner1.setZ(traffic.getContent().gibFH());
        gegner1.setVelocity(-100, -50, -20);
        
        neuesFlugzeug(true, true, false, true, 4800); //Fremdes Flugzeug 2
        traffic.toLast();
        Flugzeug gegner2 = traffic.getContent();
        gegner2.setX(-3000);
        gegner2.setY(-1500);
        gegner2.setZ(traffic.getContent().gibFH()); // Z-Koordinate setzen
        gegner2.setVelocity(150, 75, 5);
        
        gui = new FlugzeugGUI();
        tauMonitor = new TauMonitorGUI();
        
        // Alle 100ms wird ein ActionEvent ausgelöst
        Timer timer = new Timer(100, new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                // Aufruf der Simulationslogik
                schrittfuerschritt(traffic);
            }
        });
        //Programm wird gestartet
        timer.start();
    }
        
    public void neuesFlugzeug(Boolean pExistiere, Boolean pImFlug, Boolean pBinIch, Boolean pDL,double pFH){
        Random rand = new Random();
        
        Flugzeug neuesFlugzeug = new Flugzeug();
        neuesFlugzeug.setExistiere(pExistiere);
        neuesFlugzeug.setImFlug(pImFlug);
        neuesFlugzeug.setBinIch(pBinIch);
        
        //Zufallszahl für Kennzeichnungsnummer
        int zufallsZahl = rand.nextInt(99999);
        //Eigentlich tragen nur Segelflugzeuge nach dem D- Zahlen, aber ein Buchstaben-Zufallsalgorithmus ist hier unnötig
        neuesFlugzeug.setKN("D-"+ zufallsZahl);
        
        //Zufallszahl != 0000, damit andere flugzeuge nicht meine Identifikation bekommen können, abfrage ob versch. Flugzeuge die gleiche FI haben ist unnötig kompliziert
        zufallsZahl = rand.nextInt(99999);
        while(zufallsZahl == 00000){
            zufallsZahl = rand.nextInt(99999);
        }
        
        //if abfrage ob ich es bin, dann eigene FI
        if(pBinIch){
            neuesFlugzeug.setFI("ALH00000");
        }
        //sonst zufallszahl
        else{
            neuesFlugzeug.setFI("ALH"+zufallsZahl);
        }
        
        neuesFlugzeug.setDL(pDL);
        neuesFlugzeug.setFH(pFH);
        neuesFlugzeug.setZ(pFH); 
        // Z-Koordinate synchronisieren
        
        traffic.append(neuesFlugzeug);
    }
    public double berechnungTau(Flugzeug ich, Flugzeug intruder) {
        // Relativer Abstand (Vektor)
        //Abstandsvektor zwischen den Flugzeugen
        double dx = intruder.gibX() - ich.gibX();
        double dy = intruder.gibY() - ich.gibY();
        double dz = intruder.gibZ() - ich.gibZ();
        double distanzSq = dx*dx + dy*dy + dz*dz;
        //Berechnung der realen Luftlinie
        //Euklidischer Abstand ergibt sich aus dem Satz des Pythagoras. Sozusagen mehrere Dreiecjke
        double distanz = Math.sqrt(distanzSq);
        
        // Sicherheitsabfrage gegen Division durch Null
        if (distanz < 1) return 0;
        
        // Relative Geschwindigkeit mit der sich die Flugzeuge nähern -> Vorhersage der Kollision mögich (Vektor)
        double dvx = ich.gibVX() - intruder.gibVX();
        double dvy = ich.gibVY() - intruder.gibVY();
        double dvz = ich.gibVZ() - intruder.gibVZ();
        
        // Gibt an, wie schnell die Distanz abnimmt
        //Skalarprodukt/Punktprodukt verknüpfung Vektoren an eine Zahl
        double punktProdukt = dx * dvx + dy * dvy + dz * dvz;
        //reale Annäherungsrate
        double rangeRate = punktProdukt / distanz;
        
        // Wenn rangeRate <= 0, entfernen sie sich oder fliegen parallel -> abbruch und keine Rückgabe eines realistischen Wertes
        //Bei Wiederholung entfernen des Flugzeugs aus der Liste (1 Sekunde)
        if (rangeRate <= 0){ 
            traffic.getContent().erhoeheWieOft();
            if(traffic.getContent().gibWieOft()==10){
                traffic.remove();
            }
            return 9999;
        }
        
        return distanz / rangeRate;
    }
    
    private void schrittfuerschritt(List<Flugzeug> traffic) {
        //Mich finden - in dieser Implementierung werden die Flugzeuge in der Klasse Main im Code hinzugefügt, deswegen bin "ich" immer an der ersten Stelle, allerdings wird hier der Abgleich trotzdem durchgeführt (falls das programm mal erweitert wird)
        Flugzeug ich = null;
        traffic.toFirst();
        //Ganze Liste durchlaufen
        while (traffic.hasAccess()) {
            //Falls einer binIch = true
            if (traffic.getContent().gibBinIch()) {
                ich = traffic.getContent();
                //ich wird mit dem gefundenen Objekt gleichgesetzt und dann werden alle schleifen mit break; beendet
                break; //Objekt gefunden, alle aktuellen Schleifen werden beendet, somit wird nicht unnötig der rest der Liste durchlaufen
            }
            traffic.next();
        }
        
        //falls kein "ich" vorhanden ist, wird die methode mit return abgebrochen
        if (ich == null) return;
        
        //Positionen updaten und Warnungen prüfen
        //kein RA und TA (zu Beginn zumindest)
        boolean alertRA = false;
        boolean alertTA = false;
        
        //zeiger an erste Stelle und durchlaufen der gesamten Liste mit while
        traffic.toFirst();
        while (traffic.hasAccess()) {
            //aktuelles Flugzeug Objekt als f
            Flugzeug f = traffic.getContent();
            //f aktualisieren mit berechnung neuer Position nach 0,1s
            f.updatePosition(0.1);
            
            //für jedes Flugzeug, das nicht ich bin wird tau berechnet und verglichen
            if (f != ich) {
                //Tau Berechnung des Zeitpunkts Kollision zwishcen mir und f
                double tau = berechnungTau(ich, f);
                System.out.println(tau);
                //Wenn Tau untere 30s liegt, würde ein RA ausgegeben werden
                if (tau < 30){
                    alertRA = true;
                }
                //Wenn Tau unter 45s liegt würde nur ein TA ausgegeben werden
                else if (tau < 45){
                    alertTA = true;
                }
            }
            //Überprüfung des nächsten
            traffic.next();
        }
        
        //In diesem Programm ist kein GUI vorgesehen, allerdings könnte hier eine Verbindung zu einem tatsächlichen Flugzeugprogramm gemacht werden
        //GUI Ausgabe anpassen, je nachdem ob RA,TA oder nichts
        
        traffic.toFirst();
        traffic.next();
        if (alertRA) {
            //kritischer Gegner für Berechnung ob gestiegen oder gesunken werden soll
            Flugzeug kritischerGegner = null;
            // Startwert für den Vergleich
            double kleinstesTau = 999;
            
            //Suche den Gegner mit dem kleinsten Tau-Wert
            traffic.toFirst();
            while (traffic.hasAccess()) {
                Flugzeug f = traffic.getContent();
                if (f != ich) {
                    double tau = berechnungTau(ich, f);
                    if (tau < kleinstesTau) {
                        kleinstesTau = tau;
                        kritischerGegner = f;
                    }
                }
                traffic.next();
            }
            //Es muss einen kritischen Gegner geben damit es einen Alarm geben kann -> es muss ein anderes Flugzeug geben
            if(kritischerGegner != null){
                //Falls der gegner unter mir oder auf gleicher höhe ist, soll gestiegen werden
                if(ich.gibZ() >= kritischerGegner.gibZ()){
                    //Resolution Advisory Ausgabe mit Climb Anweisung
                    gui.updateAlerts(false, true, "RA : CLIMB!");
                }
                //Falls der gegner über mir ist, soll gesunken werden
                else {
                    //RA mit Descend Anweisung
                    gui.updateAlerts(false, true, "RA : DESCEND!");
                }
            }
        } 
        else if (alertTA) {
            //Flugzeug in nähe aber kein RA Fall nur Traffic Warnung
            gui.updateAlerts(true, false, "Traffic, Traffic");
        }
        else {
            //Keine Probleme Ausgabe, keine Flugzeuge in der unmittelbaren nähe
            gui.updateAlerts(false, false, "Clear of Conflict");
        }
        gui.updateTrafficList(erstelleFlugzeugListe()); 
        tauMonitor.updateTauDisplay(erstelleTauText());
    }
    private java.util.List<Flugzeug> erstelleFlugzeugListe() {
        java.util.List<Flugzeug> alle = new java.util.ArrayList<>();
        traffic.toFirst();
        while (traffic.hasAccess()) {
            alle.add(traffic.getContent());
            traffic.next();
        }
        return alle;
    }
    private String erstelleTauText() {
        StringBuilder text = new StringBuilder();
        traffic.toFirst();
        while (traffic.hasAccess()) {
            Flugzeug a = traffic.getContent();
            
            List<Flugzeug> inner = this.traffic;
            inner.toFirst();
            while (inner.hasAccess()) {
                Flugzeug b = inner.getContent();
                if (a != b) {
                    double tau = berechnungTau(a, b);
                    text.append(a.gibFI()).append(" ↔ ").append(b.gibFI())
                        .append(": τ = ")
                        .append(String.format("%.2f s", tau))
                        .append("\n");
                }
                inner.next();
            }
            traffic.next();
        }
        return text.toString();
    }
}
    
