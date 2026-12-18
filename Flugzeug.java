import java.util.Scanner;
public class Flugzeug
{
    //Existenz festlegen
    private Boolean existiere;
    //Status ob sich das Flugzeug im Flug befindet
    private Boolean imFlug;
    //Kennzeichnungsnummer
    private String KN;
    //Flugidentität -> Rufzeichen (DLH1234)
    private String FI;
    //Datalink vorhanden?
    private Boolean DL;
    //Flughöhe
    private double FH;
    
    //für abfragen ob es sich um das eigene Flugzeug handelt
    private Boolean binIch;
    
    //Variable wird mit jedem durchlauf der nach einer RA erfolgt ist erhöht, nach einer Weile wird das Flugzeug gelöscht
    private int wieOft = 0;
    
    Scanner scanner = new Scanner(System.in);
    /*
    
       */
    /*
    Es wird kein Sensor verwendet, deswegen kann keine Entfernung durch Response Time berechnet werden
    Es wird eine Position mit Koordinaten festgelegt, mit welchen im späteren Verlauf gerechnet wird
    */
   
    //Positionsvariablen
    private double posX,posY,posZ;
    
    //Geschwindigkeitsvektoren für Berechnung der Flugbahn
    private double vx, vy, vz;
    
    //Konstruktor
    public Flugzeug(){
        //
    }

    public void updatePosition(double dt) {
        //Berechnet die neuen Positionen anhand der Wiederholungsgeschwindigkeit, hier 100ms
        //Da geschwindigkeit v (velocity) * zeit t (time) zurückgelegte strecke ergibt gilt:
        //neu = alt + v*t
        this.posX += vx * dt;
        this.posY += vy * dt;
        this.posZ += vz * dt;
        this.FH = this.posZ; // Flughöhe mit Z-Achse synchronisieren
    }
    
    //Methode für die Ausgabe in der GUI, diese wird in FlugzeugGUI ganz unten aufgerufen
    public String toString() {
        return FI + " (" + KN + ") - Höhe: " + (int)FH + "m | X: " + (int)posX + " Y: " + (int)posY + " Z: " + (int) posZ;
    }

    //set Methoden zur änderung der Infos der Flugzeuge
    public void setExistiere(Boolean pExistiere){
        existiere = pExistiere;
    }
    public void setImFlug(Boolean pImFlug){
        imFlug = pImFlug;
    }
    public void setKN(String pKN){
        KN = pKN;
    }
    public void setFI(String pFI){
        FI = pFI;
    }
    public void setDL(Boolean pDL){
        DL = pDL;
    }
    public void setFH(double pFH){
        this.FH = pFH;
        this.posZ = pFH; //posZ mit FH koppeln
    }
    public void setX(double pPosX){
        posX = pPosX;
    }
    public void setY(double pPosY){
        posY = pPosY;
    }
    public void setZ(double pPosZ){
        this.posZ = pPosZ;
        pPosZ = this.FH; //gleiches wie oben
    }
    public void setBinIch(Boolean pBinIch){
        binIch = pBinIch;
    }
    public void setVelocity(double pVX, double pVY, double pVZ) {
        this.vx = pVX;
        this.vy = pVY;
        this.vz = pVZ;
    }
    
    public void erhoeheWieOft(){
        wieOft++;
    }
    
    //gib Methoden für abrufen der Infos der Flugzeuge
    public Boolean gibImFlug(){
        return imFlug;
    }
    public Boolean gibExistiere(){
        return existiere;
    }
    public String gibKN(){
        return KN;
    }
    public String gibFI(){
        return FI;
    }
    public Boolean gibDL(){
        return DL;
    }
    public double gibFH(){
        return FH;
    }
    public double gibX(){
        return posX;
    }
    public double gibY(){
        return posY;
    }
    public double gibZ(){
        return posZ;
    }
    public Boolean gibBinIch(){
        return binIch;
    }
    public double gibVX() { 
        return vx; 
    }
    public double gibVY() { 
        return vy; 
    }
    public double gibVZ() { 
        return vz; 
    }
    public int gibWieOft(){
        return wieOft;
    }
}
